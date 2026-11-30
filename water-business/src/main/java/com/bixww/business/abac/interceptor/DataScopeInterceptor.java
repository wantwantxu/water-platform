package com.bixww.business.abac.interceptor;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.auth.core.context.DataScopeContext;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据范围 MyBatis 拦截器
 *
 * 自动为标注了 @DataScope 的 Mapper 方法追加站点过滤条件。
 *
 * 工作原理：
 * 1. 拦截 MyBatis 的 query 方法
 * 2. 检查对应的 Mapper 方法是否有 @DataScope 注解
 * 3. 从 DataScopeContext 获取当前用户允许访问的站点集合
 * 4. 动态修改 SQL，追加 WHERE stcd IN (...) 条件
 */
/**
 * MyBatis 数据范围拦截器
 * <p>
 * 拦截标注了 @DataScope 注解的 Mapper 方法，自动在 SQL 中追加 stcd IN (...) 条件。
 * 当允许的站点数 > 500 时，使用临时表 JOIN 代替 IN 子句以提升性能。
 * <p>
 * 注意：此类不标注 @Component，由 DataScopeAutoConfiguration 统一注册为 MyBatis 插件。
 */
@Intercepts({
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})
})
public class DataScopeInterceptor implements Interceptor {

    private static final Logger log = LoggerFactory.getLogger(DataScopeInterceptor.class);

    /** Mapper方法 -> DataScope注解 缓存 */
    private final Map<String, DataScope> dataScopeCache = new ConcurrentHashMap<>();

    /** IN 子句每批最大数量 */
    private static final int BATCH_SIZE = 500;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 1. 获取 MappedStatement
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];

        // 只拦截 SELECT
        if (ms.getSqlCommandType() != SqlCommandType.SELECT) {
            return invocation.proceed();
        }

        // 2. 检查是否有 @DataScope 注解
        DataScope dataScope = getDataScopeAnnotation(ms);
        log.debug("DataScopeInterceptor: msId={}, hasAnnotation={}", ms.getId(), dataScope != null);
        if (dataScope == null) {
            return invocation.proceed();
        }

        log.debug("DataScopeInterceptor: msId={}, dataScope found, superAdmin={}, allowedStcds={}",
                ms.getId(), DataScopeContext.isSuperAdmin(),
                DataScopeContext.getAllowedStcds() != null ? DataScopeContext.getAllowedStcds().size() : "null");

        // 3. 检查是否超级管理员
        if (DataScopeContext.isSuperAdmin()) {
            return invocation.proceed();
        }

        // 4. 获取允许的站点编码集合
        Set<String> allowedStcds = DataScopeContext.getAllowedStcds();
        if (allowedStcds == null) {
            if (org.springframework.web.context.request.RequestContextHolder.getRequestAttributes() != null) {
                log.warn("Web 请求缺少数据范围上下文，返回空结果: msId={}", ms.getId());
                return Collections.emptyList();
            }
            return invocation.proceed();
        }
        if (allowedStcds.isEmpty()) {
            // 空集合表示没有任何站点权限，返回空结果
            log.debug("用户无任何站点权限，返回空结果: msId={}", ms.getId());
            return Collections.emptyList();
        }

        // 5. 使用替换后的 MappedStatement，确保普通四参数查询也应用数据范围
        BoundSql boundSql = ms.getBoundSql(args[1]);
        String originalSql = boundSql.getSql();
        String stationField = buildStationField(dataScope);
        String dataScopeSql = buildDataScopeSql(originalSql, stationField, allowedStcds);
        args[0] = cloneMappedStatementWithSql(ms, args[1], dataScopeSql);
        log.info("DataScope SQL 注入: msId={}, BEFORE={} chars, AFTER={} chars, contains IN={}",
                ms.getId(), originalSql.length(), dataScopeSql.length(), dataScopeSql.contains(" IN ("));

        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    public Map<String, Object> getProperties() {
        return new HashMap<>();
    }

    // ---- 内部方法 ----

    /**
     * 获取 Mapper 方法上的 @DataScope 注解
     */
    private DataScope getDataScopeAnnotation(MappedStatement ms) {
        String msId = ms.getId();
        return dataScopeCache.computeIfAbsent(msId, id -> {
            try {
                String className = id.substring(0, id.lastIndexOf("."));
                String methodName = id.substring(id.lastIndexOf(".") + 1);
                Class<?> mapperClass = Class.forName(className);

                for (Method method : mapperClass.getMethods()) {
                    if (method.getName().equals(methodName)) {
                        DataScope annotation = method.getAnnotation(DataScope.class);
                        if (annotation != null) {
                            return annotation;
                        }
                    }
                }
                return null;
            } catch (ClassNotFoundException e) {
                return null;
            }
        });
    }

    /**
     * 构建站点字段名（含表别名）
     */
    private String buildStationField(DataScope dataScope) {
        String field = dataScope.stationField();
        String alias = dataScope.tableAlias();
        if (alias != null && !alias.isEmpty()) {
            return alias + "." + field;
        }
        return field;
    }

    /**
     * 构建带数据范围过滤的 SQL。
     * 在 WHERE 子句末尾、ORDER BY / GROUP BY / LIMIT 等之前插入 AND stcd IN (...)。
     */
    private String buildDataScopeSql(String originalSql, String stationField, Set<String> allowedStcds) {
        List<SqlToken> tokens = tokenize(originalSql);
        List<Insertion> insertions = new ArrayList<>();
        Segment segment = null;
        int depth = 0;
        for (int i = 0; i < tokens.size(); i++) {
            SqlToken token = tokens.get(i);
            String text = token.text;
            if ("(".equals(text)) {
                depth++;
                continue;
            }
            if (")".equals(text)) {
                depth--;
                if (depth < 0) {
                    throw new IllegalStateException("数据范围查询括号不匹配");
                }
                continue;
            }
            if (depth != 0) {
                continue;
            }
            String keyword = text.toUpperCase(Locale.ROOT);
            if ("SELECT".equals(keyword)) {
                if (segment != null) {
                    throw new IllegalStateException("不支持的数据范围查询结构");
                }
                segment = new Segment();
                continue;
            }
            if (segment == null) {
                continue;
            }
            if ("FROM".equals(keyword)) {
                segment.fromSeen = true;
                continue;
            }
            if ("WHERE".equals(keyword) && segment.fromSeen) {
                segment.whereSeen = true;
                continue;
            }
            if (";".equals(text) || isSetOperator(tokens, i)) {
                finishSegment(segment, token.start, insertions, stationField, allowedStcds);
                segment = null;
                continue;
            }
            if (segment.fromSeen && isBoundary(tokens, i)) {
                finishSegment(segment, token.start, insertions, stationField, allowedStcds);
                segment = null;
            }
        }
        if (depth != 0) {
            throw new IllegalStateException("数据范围查询括号不匹配");
        }
        if (segment != null) {
            finishSegment(segment, originalSql.length(), insertions, stationField, allowedStcds);
        }
        if (insertions.isEmpty()) {
            throw new IllegalStateException("无法定位数据范围查询的外层 FROM 子句");
        }
        StringBuilder scopedSql = new StringBuilder(originalSql);
        for (int i = insertions.size() - 1; i >= 0; i--) {
            Insertion insertion = insertions.get(i);
            scopedSql.insert(insertion.position, insertion.sql);
        }
        return scopedSql.toString();
    }

    private void finishSegment(Segment segment, int position, List<Insertion> insertions,
                               String stationField, Set<String> allowedStcds) {
        if (!segment.fromSeen) {
            throw new IllegalStateException("不支持的数据范围查询结构");
        }
        String conjunction = segment.whereSeen ? "\nAND " : "\nWHERE ";
        insertions.add(new Insertion(position, conjunction + stationField + " IN ("
                + buildInClause(allowedStcds) + ") "));
    }

    private boolean isSetOperator(List<SqlToken> tokens, int index) {
        String keyword = tokens.get(index).text.toUpperCase(Locale.ROOT);
        return "UNION".equals(keyword) || "INTERSECT".equals(keyword) || "EXCEPT".equals(keyword);
    }

    private boolean isBoundary(List<SqlToken> tokens, int index) {
        SqlToken token = tokens.get(index);
        String keyword = token.text.toUpperCase(Locale.ROOT);
        if (isPhrase(tokens, index, "GROUP", "BY") || isPhrase(tokens, index, "ORDER", "BY")) {
            return true;
        }
        return "HAVING".equals(keyword) || "LIMIT".equals(keyword) || "OFFSET".equals(keyword)
                || "FETCH".equals(keyword) || "FOR".equals(keyword) || "WINDOW".equals(keyword)
                || "QUALIFY".equals(keyword);
    }

    private boolean isPhrase(List<SqlToken> tokens, int index, String first, String second) {
        return index + 1 < tokens.size()
                && tokens.get(index).text.equalsIgnoreCase(first)
                && tokens.get(index + 1).text.equalsIgnoreCase(second);
    }

    private List<SqlToken> tokenize(String sql) {
        List<SqlToken> tokens = new ArrayList<>();
        int index = 0;
        while (index < sql.length()) {
            char current = sql.charAt(index);
            if (Character.isWhitespace(current)) {
                index++;
                continue;
            }
            if (current == '-' && index + 1 < sql.length() && sql.charAt(index + 1) == '-') {
                index += 2;
                while (index < sql.length() && sql.charAt(index) != '\n' && sql.charAt(index) != '\r') {
                    index++;
                }
                continue;
            }
            if (current == '/' && index + 1 < sql.length() && sql.charAt(index + 1) == '*') {
                index += 2;
                int commentDepth = 1;
                while (index < sql.length() && commentDepth > 0) {
                    if (index + 1 < sql.length() && sql.charAt(index) == '/' && sql.charAt(index + 1) == '*') {
                        commentDepth++;
                        index += 2;
                    } else if (index + 1 < sql.length() && sql.charAt(index) == '*' && sql.charAt(index + 1) == '/') {
                        commentDepth--;
                        index += 2;
                    } else {
                        index++;
                    }
                }
                if (commentDepth != 0) {
                    throw new IllegalStateException("数据范围查询块注释未闭合");
                }
                continue;
            }
            if (current == '\'' || current == '"' || current == '`') {
                index = skipQuoted(sql, index, current);
                continue;
            }
            if (current == '$') {
                int delimiterEnd = index + 1;
                while (delimiterEnd < sql.length()
                        && (Character.isLetterOrDigit(sql.charAt(delimiterEnd)) || sql.charAt(delimiterEnd) == '_')) {
                    delimiterEnd++;
                }
                if (delimiterEnd < sql.length() && sql.charAt(delimiterEnd) == '$') {
                    String delimiter = sql.substring(index, delimiterEnd + 1);
                    int closing = sql.indexOf(delimiter, delimiterEnd + 1);
                    if (closing < 0) {
                        throw new IllegalStateException("数据范围查询 dollar quote 未闭合");
                    }
                    index = closing + delimiter.length();
                    continue;
                }
            }
            int start = index;
            if (Character.isLetter(current) || current == '_') {
                index++;
                while (index < sql.length()
                        && (Character.isLetterOrDigit(sql.charAt(index)) || sql.charAt(index) == '_' || sql.charAt(index) == '$')) {
                    index++;
                }
            } else {
                index++;
            }
            tokens.add(new SqlToken(sql.substring(start, index), start));
        }
        return tokens;
    }

    private int skipQuoted(String sql, int start, char quote) {
        int index = start + 1;
        while (index < sql.length()) {
            if (sql.charAt(index) == quote) {
                if (index + 1 < sql.length() && sql.charAt(index + 1) == quote) {
                    index += 2;
                    continue;
                }
                return index + 1;
            }
            index++;
        }
        throw new IllegalStateException("数据范围查询引号未闭合");
    }

    private static final class Segment {
        private boolean fromSeen;
        private boolean whereSeen;
    }

    private static final class Insertion {
        private final int position;
        private final String sql;

        private Insertion(int position, String sql) {
            this.position = position;
            this.sql = sql;
        }
    }

    private static final class SqlToken {
        private final String text;
        private final int start;

        private SqlToken(String text, int start) {
            this.text = text;
            this.start = start;
        }
    }

    /**
     * 构建 IN 子句的值部分
     */
    private String buildInClause(Set<String> stcds) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String stcd : stcds) {
            if (!first) sb.append(",");
            sb.append("'").append(stcd.replace("'", "''")).append("'");
            first = false;
        }
        return sb.toString();
    }

    /**
     * 克隆 MappedStatement 并替换其 SQL（标准 MyBatis 拦截器做法，参考 PageHelper）。
     * 直接修改 BoundSql.sql 无效，因为 MappedStatement.getBoundSql() 每次返回新对象。
     */
    @SuppressWarnings("unchecked")
    private MappedStatement cloneMappedStatementWithSql(MappedStatement ms, Object parameterObject, String newSql) {
        final BoundSql boundSql = ms.getBoundSql(parameterObject);
        final org.apache.ibatis.session.Configuration config = ms.getConfiguration();
        // 用新的 SqlSource 返回修改后的 SQL（SqlSource.getBoundSql 接收 Object parameterObject）
        org.apache.ibatis.mapping.BoundSql scopedSql = new org.apache.ibatis.mapping.BoundSql(
                config, newSql, boundSql.getParameterMappings(), boundSql.getParameterObject());
        try {
            java.lang.reflect.Field field = BoundSql.class.getDeclaredField("additionalParameters");
            field.setAccessible(true);
            Map<String, Object> additional = (Map<String, Object>) field.get(boundSql);
            if (additional != null) {
                additional.forEach(scopedSql::setAdditionalParameter);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("复制数据范围查询参数失败: " + ms.getId(), e);
        }
        org.apache.ibatis.mapping.SqlSource newSqlSource = param -> scopedSql;
        MappedStatement.Builder builder = new MappedStatement.Builder(
                ms.getConfiguration(), ms.getId(), newSqlSource, ms.getSqlCommandType());
        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.timeout(ms.getTimeout());
        builder.statementType(ms.getStatementType());
        builder.resultSetType(ms.getResultSetType());
        builder.parameterMap(ms.getParameterMap());
        builder.resultMaps(ms.getResultMaps());
        builder.cache(null);
        builder.flushCacheRequired(true);
        builder.useCache(false);
        builder.keyGenerator(ms.getKeyGenerator());
        if (ms.getKeyProperties() != null) {
            builder.keyProperty(String.join(",", ms.getKeyProperties()));
        }
        builder.lang(ms.getLang());
        builder.resultOrdered(ms.isResultOrdered());
        return builder.build();
    }

    /**
     * 构建 IN 子句的值部分。
     * 注意：原 buildTempTableSql（>500 站走 MySQL 临时表）已移除——
     * PostgreSQL 原生支持大 IN 子句，无需临时表，也不依赖 allowMultiQueries。
     */
}
