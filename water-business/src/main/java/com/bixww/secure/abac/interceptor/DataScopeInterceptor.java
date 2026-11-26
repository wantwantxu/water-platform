package com.bixww.secure.abac.interceptor;

import com.bixww.secure.abac.annotation.DataScope;
import com.bixww.secure.abac.context.DataScopeContext;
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
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class,
                        org.apache.ibatis.cache.CacheKey.class, BoundSql.class})
})
@org.springframework.stereotype.Component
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
            // null 表示不限制（超级管理员）
            return invocation.proceed();
        }
        if (allowedStcds.isEmpty()) {
            // 空集合表示没有任何站点权限，返回空结果
            log.debug("用户无任何站点权限，返回空结果: msId={}", ms.getId());
            return Collections.emptyList();
        }

        // 5. 直接修改 BoundSql.sql（6-arg query 方法接收 BoundSql 参数，可直接修改）
        BoundSql boundSql = (BoundSql) args[5];
        String originalSql = boundSql.getSql();
        String stationField = buildStationField(dataScope);
        String dataScopeSql = buildDataScopeSql(originalSql, stationField, allowedStcds);
        // 反射修改 BoundSql 的 sql 字段
        try {
            java.lang.reflect.Field sqlField = BoundSql.class.getDeclaredField("sql");
            sqlField.setAccessible(true);
            sqlField.set(boundSql, dataScopeSql);
            // 验证修改是否生效
            String after = boundSql.getSql();
            log.info("DataScope SQL 注入: BEFORE={} chars, AFTER={} chars, contains IN={}, sqlStart={}",
                    originalSql.length(), after.length(), after.contains(" IN ("),
                    after.substring(0, Math.min(80, after.length())));
        } catch (Exception e) {
            log.error("修改 BoundSql.sql 失败", e);
        }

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
        // 在 ORDER BY / GROUP BY / HAVING / LIMIT / OFFSET 之前插入条件
        String upper = originalSql.toUpperCase();
        int insertPos = originalSql.length();
        for (String kw : new String[]{" ORDER BY", " GROUP BY", " HAVING", " LIMIT", " OFFSET"}) {
            int idx = upper.indexOf(kw);
            if (idx >= 0 && idx < insertPos) {
                insertPos = idx;
            }
        }

        // 检查插入点之前是否已有 WHERE 子句
        boolean hasWhere = upper.substring(0, insertPos).contains(" WHERE");
        String conjunction = hasWhere ? " AND " : " WHERE ";

        String inClause = buildInClause(allowedStcds);
        String condition = conjunction + stationField + " IN (" + inClause + ")";

        return originalSql.substring(0, insertPos) + condition + originalSql.substring(insertPos);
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
        org.apache.ibatis.mapping.SqlSource newSqlSource = new org.apache.ibatis.mapping.SqlSource() {
            @Override
            public BoundSql getBoundSql(Object param) {
                return new BoundSql(config, newSql, boundSql.getParameterMappings(), boundSql.getParameterObject());
            }
        };
        MappedStatement.Builder builder = new MappedStatement.Builder(
                ms.getConfiguration(), ms.getId(), newSqlSource, ms.getSqlCommandType());
        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.timeout(ms.getTimeout());
        builder.statementType(ms.getStatementType());
        builder.resultSetType(ms.getResultSetType());
        builder.parameterMap(ms.getParameterMap());
        builder.resultMaps(ms.getResultMaps());
        builder.cache(ms.getCache());
        builder.flushCacheRequired(ms.isFlushCacheRequired());
        builder.useCache(ms.isUseCache());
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
