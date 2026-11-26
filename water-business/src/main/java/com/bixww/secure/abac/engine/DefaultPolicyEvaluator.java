package com.bixww.secure.abac.engine;

import com.bixww.secure.abac.model.PolicyExpression;
import com.bixww.secure.abac.model.StationAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 策略求值默认实现
 *
 * 核心流程：
 * 1. 根据角色ID列表从缓存/数据库加载策略
 * 2. 解析策略表达式为 AST
 * 3. 求值每个表达式得到 stcd 集合（利用 Redis 缓存）
 * 4. 合并所有策略结果（ALLOW 取并集，DENY 取差集）
 *
 * 注意：此类不标注 @Component，由 DataScopeAutoConfiguration 统一注册，
 * 通过构造器注入 JdbcTemplate 和 StringRedisTemplate。
 */
public class DefaultPolicyEvaluator implements PolicyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(DefaultPolicyEvaluator.class);

    /** Redis 缓存 Key 前缀 */
    private static final String CACHE_PREFIX = "abac:policy:";
    private static final String EXPRESSION_CACHE_PREFIX = "abac:expr:";
    private static final long CACHE_TTL_HOURS = 1;

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;

    /** 本地策略缓存（角色ID -> 策略列表，含 effect） */
    private final ConcurrentHashMap<String, List<PolicyInfo>> localPolicyCache = new ConcurrentHashMap<>();

    /**
     * 构造器注入
     */
    public DefaultPolicyEvaluator(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Set<String> evaluate(List<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptySet();
        }

        // 收集所有角色的策略表达式（含 ALLOW/DENY effect）
        List<PolicyInfo> allPolicies = new ArrayList<>();
        for (String roleId : roleIds) {
            allPolicies.addAll(getPolicies(roleId));
        }

        if (allPolicies.isEmpty()) {
            return Collections.emptySet();
        }

        // 检查是否包含通配符（超级管理员）
        for (PolicyInfo policy : allPolicies) {
            PolicyExpression ast = PolicyExpressionParser.parse(policy.expression);
            if (ast.isWildcard()) {
                return null; // null 表示全部站点，不限制
            }
        }

        // 求值每个策略
        Set<String> allowedStcds = new HashSet<>();
        Set<String> deniedStcds = new HashSet<>();

        for (PolicyInfo policy : allPolicies) {
            Set<String> matchedStcds = evaluateExpression(policy.expression);
            if ("ALLOW".equalsIgnoreCase(policy.effect)) {
                allowedStcds.addAll(matchedStcds);
            } else {
                deniedStcds.addAll(matchedStcds);
            }
        }

        // ALLOW 取并集，DENY 取差集
        allowedStcds.removeAll(deniedStcds);
        return allowedStcds;
    }

    @Override
    public void refreshCache(String roleId) {
        localPolicyCache.remove(roleId);
        // 清除 Redis 中该角色的策略缓存
        Set<String> keys = redisTemplate.keys(CACHE_PREFIX + roleId + ":*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        log.info("刷新角色策略缓存: roleId={}", roleId);
    }

    @Override
    public void refreshAllCache() {
        localPolicyCache.clear();
        Set<String> keys = redisTemplate.keys(CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        keys = redisTemplate.keys(EXPRESSION_CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        log.info("刷新全部策略缓存");
    }

    @Override
    public Set<String> previewExpression(String expression) {
        return evaluateExpression(expression);
    }

    // ---- 内部方法 ----

    /**
     * 获取角色对应的策略列表（含 effect，带本地缓存）
     */
    private List<PolicyInfo> getPolicies(String roleId) {
        return localPolicyCache.computeIfAbsent(roleId, this::loadPoliciesFromDB);
    }

    /**
     * 从数据库加载角色策略（保留 expression + effect）
     */
    private List<PolicyInfo> loadPoliciesFromDB(String roleId) {
        try {
            // 优先从 Redis 缓存读取（格式：expression||effect）
            String cacheKey = CACHE_PREFIX + roleId;
            List<String> cached = redisTemplate.opsForList().range(cacheKey, 0, -1);
            if (cached != null && !cached.isEmpty()) {
                List<PolicyInfo> result = new ArrayList<>();
                for (String entry : cached) {
                    int sep = entry.lastIndexOf("||");
                    if (sep > 0) {
                        result.add(new PolicyInfo(entry.substring(0, sep), entry.substring(sep + 2)));
                    } else {
                        result.add(new PolicyInfo(entry, "ALLOW"));
                    }
                }
                return result;
            }

            // 查数据库（保留 effect 字段）
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT expression, effect FROM ss_sys_data_policy WHERE role_id = ? ORDER BY priority DESC",
                    roleId
            );

            List<PolicyInfo> policies = rows.stream()
                    .map(row -> new PolicyInfo(
                            row.get("expression").toString(),
                            row.get("effect") != null ? row.get("effect").toString() : "ALLOW"))
                    .collect(Collectors.toList());

            // 写入 Redis 缓存（expression||effect 格式）
            if (!policies.isEmpty()) {
                List<String> cacheValues = policies.stream()
                        .map(p -> p.expression + "||" + p.effect)
                        .collect(Collectors.toList());
                redisTemplate.opsForList().rightPushAll(cacheKey, cacheValues);
                redisTemplate.expire(cacheKey, CACHE_TTL_HOURS, TimeUnit.HOURS);
            }

            return policies;
        } catch (Exception e) {
            log.error("加载角色策略失败: roleId={}", roleId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 求值单个策略表达式，返回匹配的 stcd 集合
     */
    private Set<String> evaluateExpression(String expression) {
        PolicyExpression ast = PolicyExpressionParser.parse(expression);
        return evaluateAST(ast);
    }

    /**
     * 递归求值 AST
     */
    private Set<String> evaluateAST(PolicyExpression expr) {
        if (expr == null || expr.isWildcard()) {
            return null; // null 表示全部
        }

        switch (expr.getType()) {
            case CONDITION:
                return evaluateCondition(expr.getAttribute(), expr.getValue());
            case AND:
                return evaluateAnd(expr.getChildren());
            case OR:
                return evaluateOr(expr.getChildren());
            default:
                return Collections.emptySet();
        }
    }

    /**
     * 求值单条件：根据属性查站点
     */
    private Set<String> evaluateCondition(String attributeName, String value) {
        StationAttribute attr = StationAttribute.fromName(attributeName);
        if (attr == null) {
            log.warn("未知的站点属性: {}", attributeName);
            return Collections.emptySet();
        }

        // 检查 Redis 缓存
        String cacheKey = EXPRESSION_CACHE_PREFIX + attributeName + ":" + value;
        String cachedStr = redisTemplate.opsForValue().get(cacheKey);
        if (cachedStr != null && !cachedStr.isEmpty()) {
            return new HashSet<>(Arrays.asList(cachedStr.split(",")));
        }

        // 查询数据库
        try {
            String sql = buildConditionSql(attr, value);
            List<String> stcds = jdbcTemplate.queryForList(sql, String.class);

            Set<String> result = new HashSet<>(stcds);

            // 写入 Redis 缓存
            if (!result.isEmpty()) {
                redisTemplate.opsForValue().set(cacheKey, String.join(",", result), CACHE_TTL_HOURS, TimeUnit.HOURS);
            }

            return result;
        } catch (Exception e) {
            log.error("查询站点条件失败: {}={}", attributeName, value, e);
            return Collections.emptySet();
        }
    }

    /**
     * 构建条件查询 SQL
     */
    private String buildConditionSql(StationAttribute attr, String value) {
        String column = attr.getColumnName();
        // 支持 LIKE 查询（值中包含 %）
        if (value.contains("%")) {
            return "SELECT stcd FROM st_stbprp_b WHERE " + column + " LIKE '" + value + "'";
        }
        // 支持 IN 查询（逗号分隔多值）
        if (value.contains(",")) {
            String inValues = Arrays.stream(value.split(","))
                    .map(v -> "'" + v.trim() + "'")
                    .collect(Collectors.joining(","));
            return "SELECT stcd FROM st_stbprp_b WHERE " + column + " IN (" + inValues + ")";
        }
        return "SELECT stcd FROM st_stbprp_b WHERE " + column + " = '" + value + "'";
    }

    /**
     * 求值 AND：取交集
     */
    private Set<String> evaluateAnd(List<PolicyExpression> children) {
        if (children == null || children.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> result = null;
        for (PolicyExpression child : children) {
            Set<String> childResult = evaluateAST(child);
            if (childResult == null) {
                // 通配符，不影响交集
                continue;
            }
            if (result == null) {
                result = new HashSet<>(childResult);
            } else {
                result.retainAll(childResult);
            }
        }

        return result != null ? result : Collections.emptySet();
    }

    /**
     * 求值 OR：取并集
     */
    private Set<String> evaluateOr(List<PolicyExpression> children) {
        if (children == null || children.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> result = new HashSet<>();
        for (PolicyExpression child : children) {
            Set<String> childResult = evaluateAST(child);
            if (childResult == null) {
                // 通配符，返回 null 表示全部
                return null;
            }
            result.addAll(childResult);
        }

        return result;
    }

    // ---- 内部类 ----

    private static class PolicyInfo {
        String expression;
        String effect;

        PolicyInfo(String expression, String effect) {
            this.expression = expression;
            this.effect = effect;
        }
    }
}
