package com.bixww.business.abac.engine;

import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.business.abac.model.PolicyExpression;
import com.bixww.business.abac.model.StationAttribute;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.charset.StandardCharsets;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 策略求值默认实现。
 *
 * 核心流程：
 * 1. 根据角色ID列表从缓存/数据库加载策略（含 priority 与 effect）
 * 2. 解析策略表达式为 AST
 * 3. 求值每个表达式得到 stcd 集合
 * 4. 按 priority 从高到低合并：DENY 优先于同优先级的 ALLOW；高优先级 DENY 不能被低优先级 ALLOW 重新放开
 *
 * 性能设计：
 * - 请求只触发一次求值，最终作用域按「角色 + 策略版本 + 站点版本」缓存；
 * - 单条件结果做本地 Caffeine + Redis 双层缓存，避免每请求反序列化大 CSV；
 * - ALLOW * + DENY 条件下推为 SQL NOT(...)，不再把全部站点拉进内存；
 * - Redis 批量删除使用 SCAN，避免 KEYS 阻塞。
 */
public class DefaultPolicyEvaluator implements PolicyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(DefaultPolicyEvaluator.class);

    private static final String CACHE_PREFIX = "abac:policy:";
    private static final String EXPRESSION_CACHE_PREFIX = "abac:expr:";
    private static final String SCOPE_CACHE_PREFIX = "abac:scope:";
    private static final String VERSION_POLICY = "abac:version:policy";
    private static final String VERSION_STATION = "abac:version:station";
    private static final long CACHE_TTL_HOURS = 1;
    private static final long SCOPE_TTL_SECONDS = 45;
    private static final long SCOPE_TTL_JITTER_SECONDS = 20;
    /** 只有小作用域才写入 Redis，避免上万站点的 CSV 在实例间反复搬运；大作用域统一走物化表。 */
    private static final int REDIS_SCOPE_MAX_STATIONS = 2000;

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;

    private final ConcurrentHashMap<String, List<PolicyInfo>> localPolicyCache = new ConcurrentHashMap<>();
    private final Cache<String, ConditionResult> conditionCache = Caffeine.newBuilder()
            .maximumSize(2000)
            .expireAfterWrite(60, TimeUnit.SECONDS)
            .build();
    private final Cache<String, ScopeResult> scopeCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfter(new Expiry<String, ScopeResult>() {
                @Override
                public long expireAfterCreate(String key, ScopeResult value, long currentTime) {
                    return TimeUnit.SECONDS.toNanos(SCOPE_TTL_SECONDS
                            + (long) (Math.random() * SCOPE_TTL_JITTER_SECONDS));
                }

                @Override
                public long expireAfterUpdate(String key, ScopeResult value, long currentTime, long currentDuration) {
                    return expireAfterCreate(key, value, currentTime);
                }

                @Override
                public long expireAfterRead(String key, ScopeResult value, long currentTime, long currentDuration) {
                    return currentDuration;
                }
            })
            .build();
    private final Cache<String, String> versionCache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(5, TimeUnit.SECONDS)
            .build();
    /** 已物化作用域的版本登记（本地镜像）；物化数据持久化在 ss_sys_abac_scope。 */
    private final Cache<String, String> materializedVersionCache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(60, TimeUnit.SECONDS)
            .build();

    private volatile Boolean basinCodeColumnAvailable;

    public DefaultPolicyEvaluator(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Set<String> evaluate(List<String> roleIds) {
        AbacMetrics.recordEvaluation();
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptySet();
        }
        String version = scopeVersion(roleIds);
        String cacheKey = cacheKey(roleIds, version);
        ScopeResult local = version == null ? null : scopeCache.getIfPresent(cacheKey);
        if (local != null) {
            AbacMetrics.recordScopeCacheHit();
            return local.getStcds();
        }
        if (version != null) {
            ScopeResult shared = readSharedScope(cacheKey);
            if (shared != null) {
                scopeCache.put(cacheKey, shared);
                AbacMetrics.recordScopeCacheHit();
                return shared.getStcds();
            }
        }
        AbacMetrics.recordScopeCacheMiss();

        ScopeResult result = doEvaluate(roleIds);
        if (version != null) {
            scopeCache.put(cacheKey, result);
            writeSharedScope(cacheKey, result);
        }
        return result.getStcds();
    }

    @Override
    public String scopeVersion(List<String> roleIds) {
        List<String> normalized = normalizeRoles(roleIds);
        if (normalized.isEmpty()) {
            return "empty";
        }
        String rolesKey = String.join(",", normalized);
        String cached = versionCache.getIfPresent(rolesKey);
        if (cached != null) {
            return cached;
        }
        String version = rolesKey + "|p" + readVersion(VERSION_POLICY) + "|s" + readVersion(VERSION_STATION);
        versionCache.put(rolesKey, version);
        return version;
    }

    @Override
    public void invalidateScopeCaches() {
        scopeCache.invalidateAll();
        versionCache.invalidateAll();
        materializedVersionCache.invalidateAll();
    }

    @Override
    public void bumpPolicyVersion() {
        incrementVersion(VERSION_POLICY);
        invalidateScopeCaches();
    }

    @Override
    public void bumpStationVersion() {
        incrementVersion(VERSION_STATION);
        conditionCache.invalidateAll();
        invalidateScopeCaches();
    }

    /**
     * 确保角色组合的授权关系已物化到 ss_sys_abac_scope。
     *
     * 物化键只取角色集合（不含版本），因此版本变化后仍在同一个键上覆盖写入，
     * SQL 参数恒定、可复用执行计划；版本登记在 ss_sys_abac_scope_binding，
     * 授权变更时按登记的 role_ids 增量重算，不再依赖 TTL 全量重建。
     */
    @Override
    public String ensureScope(List<String> roleIds, String version, Set<String> allowedStcds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return null;
        }
        List<String> normalized = normalizeRoles(roleIds);
        String rolesKey = String.join(",", normalized);
        String scopeKey = org.springframework.util.DigestUtils.md5DigestAsHex(
                rolesKey.getBytes(StandardCharsets.UTF_8));
        String cached = materializedVersionCache.getIfPresent(scopeKey);
        if (version != null && version.equals(cached)) {
            return "table:" + scopeKey;
        }
        try {
            // 本地缓存过期不等于授权变化：以 binding 表登记的版本为准，避免周期性全量重建。
            String storedVersion = readBindingVersion(scopeKey);
            boolean upToDate = storedVersion != null && storedVersion.equals(version);
            if (!upToDate) {
                materializeScope(scopeKey, rolesKey, version, allowedStcds);
            }
            if (version != null) {
                materializedVersionCache.put(scopeKey, version);
            }
            return "table:" + scopeKey;
        } catch (Exception e) {
            log.warn("物化角色作用域失败，退化为数组绑定: scopeKey={}", scopeKey, e);
            materializedVersionCache.invalidate(scopeKey);
            return null;
        }
    }

    /**
     * 在单一键上覆盖写入物化数据并登记版本。空集合也会登记（物化表无对应行，查询结果自然为空）。
     */
    private void materializeScope(String scopeKey, String rolesKey, String version, Set<String> allowedStcds) {
        jdbcTemplate.update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", scopeKey);
        if (allowedStcds != null && !allowedStcds.isEmpty()) {
            List<Object[]> batch = new ArrayList<>(allowedStcds.size());
            for (String stcd : allowedStcds) {
                batch.add(new Object[]{scopeKey, stcd});
            }
            jdbcTemplate.batchUpdate(
                    "INSERT INTO ss_sys_abac_scope (scope_key, stcd) VALUES (?, ?)", batch);
        }
        // 完整版本写入 policy_ver 供比对；p/s 拆分值仅作审计追溯。
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ss_sys_abac_scope_binding WHERE scope_key = ?", Integer.class, scopeKey);
        if (count == null || count == 0) {
            jdbcTemplate.update(
                    "INSERT INTO ss_sys_abac_scope_binding (scope_key, role_ids, policy_ver, station_ver, update_time) "
                            + "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)",
                    scopeKey, rolesKey, version, version);
        } else {
            jdbcTemplate.update(
                    "UPDATE ss_sys_abac_scope_binding SET role_ids = ?, policy_ver = ?, station_ver = ?, "
                            + "update_time = CURRENT_TIMESTAMP WHERE scope_key = ?",
                    rolesKey, version, version, scopeKey);
        }
    }

    private String readBindingVersion(String scopeKey) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT policy_ver FROM ss_sys_abac_scope_binding WHERE scope_key = ?",
                    String.class, scopeKey);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 授权变更后的增量重算：只处理登记过的角色组合。
     * changedRoleId 为 null 表示站点属性变更，需要重算所有组合。
     */
    @Override
    public int rebuildAffectedScopes(String changedRoleId) {
        List<String[]> bindings;
        try {
            bindings = jdbcTemplate.query(
                    "SELECT scope_key, role_ids FROM ss_sys_abac_scope_binding",
                    (rs, rowNum) -> new String[]{rs.getString("scope_key"), rs.getString("role_ids")});
            if (changedRoleId != null) {
                bindings = bindings.stream()
                        .filter(row -> containsRole(row[1], changedRoleId))
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.warn("读取作用域登记表失败，跳过增量重算", e);
            return 0;
        }
        int rebuilt = 0;
        for (String[] binding : bindings) {
            String scopeKey = binding[0];
            String rolesKey = binding[1];
            List<String> roles = Arrays.stream(rolesKey.split(","))
                    .filter(s -> !s.isEmpty()).collect(Collectors.toList());
            try {
                ScopeResult result = doEvaluate(roles);
                materializeScope(scopeKey, rolesKey, scopeVersion(roles),
                        result.isAll() ? null : result.getStcds());
                materializedVersionCache.invalidate(scopeKey);
                rebuilt++;
            } catch (Exception e) {
                log.warn("增量重算角色组合失败: scopeKey={}", scopeKey, e);
            }
        }
        if (rebuilt > 0) {
            invalidateScopeCaches();
        }
        return rebuilt;
    }

    private boolean containsRole(String rolesKey, String roleId) {
        if (rolesKey == null || roleId == null) {
            return false;
        }
        for (String role : rolesKey.split(",")) {
            if (roleId.equals(role)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void refreshCache(String roleId) {
        localPolicyCache.remove(roleId);
        redisTemplate.delete(CACHE_PREFIX + roleId);
        deleteByPattern(CACHE_PREFIX + "*");
        deleteByPattern(EXPRESSION_CACHE_PREFIX + "*");
        conditionCache.invalidateAll();
        invalidateScopeCaches();
        log.info("刷新角色策略缓存: roleId={}", roleId);
    }

    @Override
    public void refreshAllCache() {
        localPolicyCache.clear();
        deleteByPattern(CACHE_PREFIX + "*");
        deleteByPattern(EXPRESSION_CACHE_PREFIX + "*");
        deleteByPattern(SCOPE_CACHE_PREFIX + "*");
        conditionCache.invalidateAll();
        invalidateScopeCaches();
        log.info("刷新全部策略缓存");
    }

    @Override
    public Set<String> previewExpression(String expression) {
        AbacMetrics.recordEvaluation();
        PolicyExpression ast = PolicyExpressionParser.parse(expression);
        return evaluateAST(ast);
    }

    // ---- 内部方法 ----

    private ScopeResult doEvaluate(List<String> roleIds) {
        List<PolicyInfo> allPolicies = new ArrayList<>();
        for (String roleId : roleIds) {
            allPolicies.addAll(getPolicies(roleId));
        }
        if (allPolicies.isEmpty()) {
            return ScopeResult.of(Collections.emptySet());
        }

        // DENY 在同优先级下先处理；高优先级 DENY 不会被低优先级 ALLOW 重新放开。
        allPolicies.sort(Comparator
                .comparingInt((PolicyInfo p) -> p.priority).reversed()
                .thenComparing(p -> "DENY".equalsIgnoreCase(p.effect) ? 0 : 1));

        boolean allowWildcard = false;
        boolean denyWildcard = false;
        Set<String> allowed = new HashSet<>();
        Map<String, Integer> deniedPriority = new HashMap<>();
        List<PolicyExpression> denyExpressions = new ArrayList<>();

        for (PolicyInfo policy : allPolicies) {
            PolicyExpression ast;
            try {
                ast = PolicyExpressionParser.parse(policy.expression);
            } catch (IllegalArgumentException e) {
                log.error("角色存在无效数据策略，按无权限处理: {}", e.getMessage());
                return ScopeResult.of(Collections.emptySet());
            }
            if (ast.isWildcard()) {
                if ("ALLOW".equalsIgnoreCase(policy.effect)) {
                    allowWildcard = true;
                } else {
                    denyWildcard = true;
                }
                continue;
            }

            Set<String> matched = evaluateExpression(policy.expression);
            if (matched == null) {
                matched = Collections.emptySet();
            }
            if ("ALLOW".equalsIgnoreCase(policy.effect)) {
                for (String stcd : matched) {
                    Integer priorDeny = deniedPriority.get(stcd);
                    if (priorDeny == null || policy.priority > priorDeny) {
                        allowed.add(stcd);
                    }
                }
            } else {
                denyExpressions.add(ast);
                for (String stcd : matched) {
                    allowed.remove(stcd);
                    Integer prior = deniedPriority.get(stcd);
                    if (prior == null || policy.priority > prior) {
                        deniedPriority.put(stcd, policy.priority);
                    }
                }
            }
        }

        // 显式 DENY * 是最终否决，避免配置歧义时越权。
        if (denyWildcard) {
            return ScopeResult.of(Collections.emptySet());
        }
        if (allowWildcard) {
            if (denyExpressions.isEmpty()) {
                return ScopeResult.all();
            }
            return ScopeResult.of(queryAllowedExceptDenied(denyExpressions));
        }
        return ScopeResult.of(allowed);
    }

    /**
     * ALLOW * 且有 DENY 条件时，把排除条件下推到数据库，避免拉全表到内存求差集。
     */
    private Set<String> queryAllowedExceptDenied(List<PolicyExpression> denyExpressions) {
        StringBuilder predicate = new StringBuilder();
        List<Object> args = new ArrayList<>();
        for (int i = 0; i < denyExpressions.size(); i++) {
            if (i > 0) {
                predicate.append(" OR ");
            }
            appendExpressionPredicate(denyExpressions.get(i), predicate, args);
        }
        String sql = "SELECT stcd FROM st_stbprp_b WHERE NOT (" + predicate + ")";
        try {
            return new HashSet<>(jdbcTemplate.queryForList(sql, args.toArray(), String.class));
        } catch (Exception e) {
            log.error("下推 DENY 条件查询失败，按无权限处理", e);
            return Collections.emptySet();
        }
    }

    private List<PolicyInfo> getPolicies(String roleId) {
        return localPolicyCache.computeIfAbsent(roleId, this::loadPoliciesFromDB);
    }

    private List<PolicyInfo> loadPoliciesFromDB(String roleId) {
        try {
            String cacheKey = CACHE_PREFIX + roleId;
            List<String> cached = redisTemplate.opsForList().range(cacheKey, 0, -1);
            if (cached != null && !cached.isEmpty()) {
                List<PolicyInfo> result = new ArrayList<>();
                for (String entry : cached) {
                    String[] parts = entry.split("\\|\\|", -1);
                    if (parts.length >= 2) {
                        int priority = parseInt(parts[parts.length - 1], 0);
                        String effect = parts[parts.length - 2];
                        String expression = parts.length > 2
                                ? String.join("||", Arrays.copyOf(parts, parts.length - 2))
                                : parts[0];
                        result.add(new PolicyInfo(expression, effect, priority));
                    } else {
                        result.add(new PolicyInfo(entry, "ALLOW", 0));
                    }
                }
                return result;
            }

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT expression, effect, priority FROM ss_sys_data_policy WHERE role_id = ? ORDER BY priority DESC",
                    roleId
            );
            List<PolicyInfo> policies = rows.stream()
                    .map(row -> new PolicyInfo(
                            String.valueOf(row.get("expression")),
                            row.get("effect") != null ? row.get("effect").toString() : "ALLOW",
                            parseInt(row.get("priority"), 0)))
                    .collect(Collectors.toList());

            if (!policies.isEmpty()) {
                List<String> cacheValues = policies.stream()
                        .map(p -> p.expression + "||" + p.effect + "||" + p.priority)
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

    private Set<String> evaluateExpression(String expression) {
        return evaluateAST(PolicyExpressionParser.parse(expression));
    }

    private Set<String> evaluateAST(PolicyExpression expr) {
        if (expr == null || expr.isWildcard()) {
            return null;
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

    private Set<String> evaluateCondition(String attributeName, String value) {
        StationAttribute attr = StationAttribute.fromName(attributeName);
        if (attr == null) {
            log.warn("未知的站点属性: {}", attributeName);
            return Collections.emptySet();
        }
        String cacheKey = attributeName + ":" + value;
        ConditionResult local = conditionCache.getIfPresent(cacheKey);
        if (local != null) {
            return local.getStcds();
        }
        String valueHash = org.springframework.util.DigestUtils.md5DigestAsHex(
                value.getBytes(StandardCharsets.UTF_8));
        String redisKey = EXPRESSION_CACHE_PREFIX + attributeName + ":" + valueHash;
        try {
            String cachedStr = redisTemplate.opsForValue().get(redisKey);
            if (cachedStr != null) {
                ConditionResult cached = parseConditionResult(cachedStr);
                conditionCache.put(cacheKey, cached);
                return cached.getStcds();
            }
        } catch (Exception e) {
            log.debug("读取条件缓存失败，回源数据库", e);
        }

        try {
            List<Object> args = new ArrayList<>();
            String sql = buildConditionSql(attr, value, args);
            List<String> stcds = jdbcTemplate.queryForList(sql, args.toArray(), String.class);
            ConditionResult result = ConditionResult.of(stcds);
            conditionCache.put(cacheKey, result);
            try {
                redisTemplate.opsForValue().set(redisKey, serialize(result.getStcds()),
                        CACHE_TTL_HOURS, TimeUnit.HOURS);
            } catch (Exception e) {
                log.debug("写入条件缓存失败，忽略", e);
            }
            return result.getStcds();
        } catch (Exception e) {
            log.error("查询站点条件失败: {}={}", attributeName, value, e);
            return Collections.emptySet();
        }
    }

    /**
     * 构建单条件谓词；basin_code 同时兼容真实流域编码列 bscd 与历史名称列 bsnm。
     */
    private String buildConditionPredicate(StationAttribute attr, String value, List<Object> args) {
        String operator;
        List<Object> values = new ArrayList<>();
        if (value.contains("%")) {
            operator = "LIKE";
            values.add(value);
        } else if (value.contains(",")) {
            operator = "IN";
            for (String part : value.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    values.add(trimmed);
                }
            }
            if (values.isEmpty()) {
                return "1 = 0";
            }
        } else {
            operator = "=";
            values.add(value);
        }

        if (attr == StationAttribute.BASIN_CODE && hasBasinCodeColumn()) {
            args.addAll(values);
            String bscdPredicate = singleColumnPredicate("bscd", operator, values.size());
            args.addAll(values);
            String bsnmPredicate = singleColumnPredicate("bsnm", operator, values.size());
            return "(" + bscdPredicate + " OR " + bsnmPredicate + ")";
        }
        args.addAll(values);
        return singleColumnPredicate(attr.getColumnName(), operator, values.size());
    }

    /**
     * basin_code 应映射到流域编码列 bscd；未执行迁移脚本的库继续回退到 bsnm，避免 SQL 报错。
     */
    private boolean hasBasinCodeColumn() {
        Boolean cached = basinCodeColumnAvailable;
        if (cached != null) {
            return cached;
        }
        boolean available = false;
        try {
            DataSource dataSource = jdbcTemplate.getDataSource();
            if (dataSource != null) {
                try (Connection connection = dataSource.getConnection();
                     ResultSet columns = connection.getMetaData().getColumns(null, null, "st_stbprp_b", "bscd")) {
                    available = columns.next();
                }
            }
        } catch (Exception e) {
            log.debug("检测 bscd 列失败，使用兼容列 bsnm", e);
        }
        basinCodeColumnAvailable = available;
        return available;
    }

    private String singleColumnPredicate(String column, String operator, int valueCount) {
        if ("IN".equals(operator)) {
            StringJoiner joiner = new StringJoiner(",", "(", ")");
            for (int i = 0; i < valueCount; i++) {
                joiner.add("?");
            }
            return column + " IN " + joiner.toString();
        }
        // 等号/LIKE 只需要一个参数；argsOffset 仅用于保持方法签名一致。
        return column + " " + operator + " ?";
    }

    private String buildConditionSql(StationAttribute attr, String value, List<Object> args) {
        return "SELECT stcd FROM st_stbprp_b WHERE " + buildConditionPredicate(attr, value, args);
    }

    /**
     * 把表达式 AST 转成可在数据库执行的谓词，供 DENY 下推使用。
     */
    private void appendExpressionPredicate(PolicyExpression expr, StringBuilder sb, List<Object> args) {
        if (expr == null || expr.isWildcard()) {
            sb.append("1 = 1");
            return;
        }
        switch (expr.getType()) {
            case CONDITION:
                StationAttribute attr = StationAttribute.fromName(expr.getAttribute());
                if (attr == null) {
                    sb.append("1 = 0");
                } else {
                    sb.append(buildConditionPredicate(attr, expr.getValue(), args));
                }
                break;
            case AND:
            case OR:
                List<PolicyExpression> children = expr.getChildren();
                if (children == null || children.isEmpty()) {
                    sb.append("1 = 0");
                    break;
                }
                sb.append("(");
                for (int i = 0; i < children.size(); i++) {
                    if (i > 0) {
                        sb.append(expr.getType() == PolicyExpression.ExpressionType.AND ? " AND " : " OR ");
                    }
                    appendExpressionPredicate(children.get(i), sb, args);
                }
                sb.append(")");
                break;
            default:
                sb.append("1 = 0");
        }
    }

    private Set<String> evaluateAnd(List<PolicyExpression> children) {
        if (children == null || children.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = null;
        for (PolicyExpression child : children) {
            Set<String> childResult = evaluateAST(child);
            if (childResult == null) {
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

    private Set<String> evaluateOr(List<PolicyExpression> children) {
        if (children == null || children.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();
        for (PolicyExpression child : children) {
            Set<String> childResult = evaluateAST(child);
            if (childResult == null) {
                return null;
            }
            result.addAll(childResult);
        }
        return result;
    }

    private List<String> normalizeRoles(List<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> roles = roleIds.stream().filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
        return roles;
    }

    private String cacheKey(List<String> roleIds, String version) {
        String identity = String.join(",", normalizeRoles(roleIds)) + "|" + version;
        return SCOPE_CACHE_PREFIX + org.springframework.util.DigestUtils.md5DigestAsHex(
                identity.getBytes(StandardCharsets.UTF_8));
    }

    private String readVersion(String key) {
        try {
            String value = redisTemplate.opsForValue().get(key);
            return value == null ? "0" : value;
        } catch (Exception e) {
            return "0";
        }
    }

    private void incrementVersion(String key) {
        try {
            Long value = redisTemplate.opsForValue().increment(key);
            if (value != null) {
                redisTemplate.opsForValue().set(key, String.valueOf(value));
            }
        } catch (Exception e) {
            log.debug("递增授权版本失败: {}", key, e);
        }
    }

    private ScopeResult readSharedScope(String cacheKey) {
        try {
            String value = redisTemplate.opsForValue().get(cacheKey);
            if (value == null) {
                return null;
            }
            if ("ALL".equals(value)) {
                return ScopeResult.all();
            }
            return ScopeResult.of(parseConditionResult(value).getStcds());
        } catch (Exception e) {
            log.debug("读取共享作用域缓存失败", e);
            return null;
        }
    }

    private void writeSharedScope(String cacheKey, ScopeResult result) {
        Set<String> stcds = result.getStcds();
        if (!result.isAll() && stcds != null && stcds.size() > REDIS_SCOPE_MAX_STATIONS) {
            return;
        }
        try {
            String value = result.isAll() ? "ALL" : serialize(stcds);
            redisTemplate.opsForValue().set(cacheKey, value, SCOPE_TTL_SECONDS + SCOPE_TTL_JITTER_SECONDS,
                    TimeUnit.SECONDS);
        } catch (Exception e) {
            log.debug("写入共享作用域缓存失败", e);
        }
    }

    private ConditionResult parseConditionResult(String value) {
        if (value.isEmpty()) {
            return ConditionResult.of(Collections.emptySet());
        }
        return ConditionResult.of(Arrays.asList(value.split(",")));
    }

    private String serialize(Set<String> stcds) {
        return stcds == null ? "" : String.join(",", stcds);
    }

    private void deleteByPattern(String pattern) {
        Set<String> keys = scanKeys(pattern);
        if (!keys.isEmpty()) {
            try {
                redisTemplate.delete(keys);
            } catch (Exception e) {
                log.debug("删除缓存键失败: pattern={}", pattern, e);
            }
        }
    }

    private Set<String> scanKeys(String pattern) {
        Set<String> keys = new HashSet<>();
        try {
            Cursor<byte[]> cursor = redisTemplate.executeWithStickyConnection(connection ->
                    connection.scan(ScanOptions.scanOptions().match(pattern).count(500).build()));
            if (cursor == null) {
                return keys;
            }
            try {
                while (cursor.hasNext()) {
                    keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
                }
            } finally {
                cursor.close();
            }
        } catch (Exception e) {
            log.debug("SCAN 缓存键失败: pattern={}", pattern, e);
        }
        return keys;
    }

    private static int parseInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // ---- 内部类 ----

    private static final class PolicyInfo {
        final String expression;
        final String effect;
        final int priority;

        PolicyInfo(String expression, String effect, int priority) {
            this.expression = expression;
            this.effect = effect;
            this.priority = priority;
        }
    }

    private static final class ConditionResult {
        private final Set<String> stcds;

        private ConditionResult(Set<String> stcds) {
            this.stcds = Collections.unmodifiableSet(stcds);
        }

        static ConditionResult of(Collection<String> stcds) {
            return new ConditionResult(new HashSet<>(stcds == null ? Collections.emptySet() : stcds));
        }

        Set<String> getStcds() {
            return stcds;
        }
    }

    private static final class ScopeResult {
        private final Set<String> stcds;
        private final boolean all;

        private ScopeResult(Set<String> stcds, boolean all) {
            this.stcds = all ? null : Collections.unmodifiableSet(stcds == null ? Collections.emptySet() : stcds);
            this.all = all;
        }

        static ScopeResult all() {
            return new ScopeResult(null, true);
        }

        static ScopeResult of(Set<String> stcds) {
            return new ScopeResult(stcds, false);
        }

        boolean isAll() {
            return all;
        }

        Set<String> getStcds() {
            return all ? null : stcds;
        }
    }
}
