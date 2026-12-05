package com.bixww.business.abac.interceptor;

import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.business.abac.engine.AbacMetrics;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.mapping.SqlSource;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.StringTypeHandler;
import org.apache.ibatis.type.TypeHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * MyBatis 数据范围拦截器。
 *
 * 拦截标注了 @DataScope 的 SELECT，按当前数据范围追加站点过滤条件：
 * - 有站点权限：统一用标准 SQL 的 EXISTS semi-join 查询 ss_sys_abac_scope 物化表，
 *   SQL 长度恒定、可复用执行计划，不依赖数组/RLS 等数据库专有语法；
 * - 无站点权限或完全没有上下文：注入 AND 1 = 0，保证标量查询也能正确返回 0/null，且 fail-closed；
 * - 按「MappedStatement + 授权版本 + SQL 结构」缓存改写后的 Statement，避免每次请求重新 clone。
 */
@Intercepts({
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})
})
public class DataScopeInterceptor implements Interceptor {

    private static final Logger log = LoggerFactory.getLogger(DataScopeInterceptor.class);

    private static final String SCOPE_PARAM = "__abacScopeStcds";

    private final Map<String, DataScope> dataScopeCache = new ConcurrentHashMap<>();
    private final Cache<String, MappedStatement> statementCache = Caffeine.newBuilder()
            .maximumSize(256)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        if (ms.getSqlCommandType() != SqlCommandType.SELECT) {
            return invocation.proceed();
        }

        DataScope dataScope = getDataScopeAnnotation(ms);
        if (dataScope == null) {
            return invocation.proceed();
        }

        DataScopeContext.ScopeSnapshot snapshot = DataScopeContext.getSnapshot();
        if (snapshot == null) {
            // 后台线程/消息消费者没有上下文：不再放行，统一按无权限处理。
            log.warn("数据范围上下文缺失，按无权限处理: msId={}", ms.getId());
            args[0] = buildScopedStatement(ms, ms.getBoundSql(args[1]).getSql(),
                    buildStationField(dataScope), null, false, true, false);
            AbacMetrics.recordSqlInjection(0);
            return invocation.proceed();
        }
        if (snapshot.isSuperAdmin()) {
            return invocation.proceed();
        }

        Set<String> allowedStcds = snapshot.getAllowedStcds();
        if (allowedStcds == null || allowedStcds.isEmpty()) {
            log.debug("用户无任何站点权限: msId={}", ms.getId());
            args[0] = buildScopedStatement(ms, ms.getBoundSql(args[1]).getSql(),
                    buildStationField(dataScope), null, false, true, false);
            AbacMetrics.recordSqlInjection(0);
            return invocation.proceed();
        }

        String originalSql = ms.getBoundSql(args[1]).getSql();
        String stationField = buildStationField(dataScope);
        String version = snapshot.getVersion();
        int tableMarker = version == null ? -1 : version.indexOf("|table:");
        if (tableMarker >= 0) {
            String tableKey = version.substring(tableMarker + 1);
            String key = ms.getId() + "|" + version + "|" + Integer.toHexString(originalSql.hashCode())
                    + "|" + stationField;
            args[0] = statementCache.get(key, ignored ->
                    buildScopedStatement(ms, originalSql, stationField, tableKey, false, false, true));
        } else if (version != null) {
            String key = ms.getId() + "|" + version + "|" + Integer.toHexString(originalSql.hashCode())
                    + "|" + stationField;
            MappedStatement scoped = statementCache.get(key, ignored ->
                    buildScopedStatement(ms, originalSql, stationField,
                            allowedStcds.toArray(new String[0]), true, false, false));
            args[0] = scoped;
        } else {
            // 未由引擎设置版本的调用方（兼容旧代码）退化为字面量 IN，不缓存。
            args[0] = buildScopedStatement(ms, originalSql, stationField,
                    allowedStcds.toArray(new String[0]), false, false, false);
        }
        AbacMetrics.recordSqlInjection(allowedStcds.size());
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 暂无可配置属性
    }

    // ---- 内部方法 ----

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

    private String buildStationField(DataScope dataScope) {
        String field = dataScope.stationField();
        String alias = dataScope.tableAlias();
        if (alias != null && !alias.isEmpty()) {
            return alias + "." + field;
        }
        return field;
    }

    /**
     * 构建带数据范围过滤的 SQL（字面量模式，供测试与兼容路径使用）。
     */
    private String buildDataScopeSql(String originalSql, String stationField, Set<String> allowedStcds) {
        return buildRewrite(originalSql, stationField, allowedStcds, false, false, false).sql;
    }

    private Rewrite buildRewrite(String originalSql, String stationField, Set<String> allowedStcds,
                                 boolean bindArray, boolean denyAll, boolean tableMode) {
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
                finishSegment(segment, token.start, insertions, stationField, allowedStcds, bindArray, denyAll, tableMode);
                segment = null;
                continue;
            }
            if (segment.fromSeen && isBoundary(tokens, i)) {
                finishSegment(segment, token.start, insertions, stationField, allowedStcds, bindArray, denyAll, tableMode);
                segment = null;
            }
        }
        if (depth != 0) {
            throw new IllegalStateException("数据范围查询括号不匹配");
        }
        if (segment != null) {
            finishSegment(segment, originalSql.length(), insertions, stationField, allowedStcds,
                    bindArray, denyAll, tableMode);
        }
        if (insertions.isEmpty()) {
            throw new IllegalStateException("无法定位数据范围查询的外层 FROM 子句");
        }

        // 参数和占位符都按从左到右的插入顺序编号：左侧每插入一个 ?，后续占位符索引就右移一位。
        List<Integer> parameterIndexes = new ArrayList<>();
        for (int i = 0; i < insertions.size(); i++) {
            Insertion insertion = insertions.get(i);
            if (insertion.bindParameter) {
                parameterIndexes.add(countPlaceholdersBefore(originalSql, insertion.position) + i);
            }
        }
        // 字符串按从右到左插入，避免前面的插入改变后面的位置。
        StringBuilder scopedSql = new StringBuilder(originalSql);
        for (int i = insertions.size() - 1; i >= 0; i--) {
            scopedSql.insert(insertions.get(i).position, insertions.get(i).sql);
        }
        return new Rewrite(scopedSql.toString(), parameterIndexes);
    }

    private void finishSegment(Segment segment, int position, List<Insertion> insertions,
                               String stationField, Set<String> allowedStcds,
                               boolean bindArray, boolean denyAll, boolean tableMode) {
        if (!segment.fromSeen) {
            throw new IllegalStateException("不支持的数据范围查询结构");
        }
        String conjunction = segment.whereSeen ? "\nAND " : "\nWHERE ";
        String condition;
        boolean bindParameter = false;
        if (denyAll) {
            condition = "1 = 0";
        } else if (tableMode) {
            condition = "EXISTS (SELECT 1 FROM ss_sys_abac_scope abac_scope "
                    + "WHERE abac_scope.scope_key = ? AND abac_scope.stcd = " + stationField + ")";
            bindParameter = true;
        } else if (bindArray) {
            condition = stationField + " = ANY(?)";
            bindParameter = true;
        } else {
            condition = stationField + " IN (" + buildInClause(allowedStcds) + ")";
        }
        insertions.add(new Insertion(position, conjunction + condition + " ", bindParameter));
    }

    private int countPlaceholdersBefore(String sql, int position) {
        int count = 0;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean lineComment = false;
        boolean blockComment = false;
        for (int i = 0; i < Math.min(position, sql.length()); i++) {
            char c = sql.charAt(i);
            char next = i + 1 < sql.length() ? sql.charAt(i + 1) : 0;
            if (lineComment) {
                if (c == '\n' || c == '\r') {
                    lineComment = false;
                }
                continue;
            }
            if (blockComment) {
                if (c == '*' && next == '/') {
                    blockComment = false;
                    i++;
                }
                continue;
            }
            if (inSingleQuote) {
                if (c == '\'' && next == '\'') {
                    i++;
                } else if (c == '\'') {
                    inSingleQuote = false;
                }
                continue;
            }
            if (inDoubleQuote) {
                if (c == '"' && next == '"') {
                    i++;
                } else if (c == '"') {
                    inDoubleQuote = false;
                }
                continue;
            }
            if (c == '-' && next == '-') {
                lineComment = true;
                i++;
            } else if (c == '/' && next == '*') {
                blockComment = true;
                i++;
            } else if (c == '\'') {
                inSingleQuote = true;
            } else if (c == '"') {
                inDoubleQuote = true;
            } else if (c == '?') {
                count++;
            }
        }
        return count;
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

    private String buildInClause(Set<String> stcds) {
        if (stcds == null || stcds.isEmpty()) {
            return "1 = 0";
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String stcd : stcds) {
            if (!first) {
                sb.append(",");
            }
            sb.append("'").append(stcd.replace("'", "''")).append("'");
            first = false;
        }
        return sb.toString();
    }

    private MappedStatement buildScopedStatement(MappedStatement ms, String originalSql, String stationField,
                                                 Object scopeValue, boolean bindArray,
                                                 boolean denyAll, boolean tableMode) {
        Set<String> stcds = scopeValue instanceof String[]
                ? new LinkedHashSet<>(Arrays.asList((String[]) scopeValue)) : Collections.emptySet();
        Rewrite rewrite = buildRewrite(originalSql, stationField, stcds, bindArray, denyAll, tableMode);
        Configuration config = ms.getConfiguration();
        boolean arrayParam = scopeValue instanceof String[];
        Class<?> paramType = arrayParam ? String[].class : String.class;
        TypeHandler<?> typeHandler = arrayParam ? new StationArrayTypeHandler() : new StringTypeHandler();
        SqlSource scopedSource = parameterObject -> {
            BoundSql base = ms.getBoundSql(parameterObject);
            List<ParameterMapping> mappings = new ArrayList<>(base.getParameterMappings());
            for (int index : rewrite.parameterIndexes) {
                mappings.add(Math.min(index, mappings.size()), new ParameterMapping.Builder(
                        config, SCOPE_PARAM, paramType).typeHandler(typeHandler).build());
            }
            BoundSql scoped = new BoundSql(config, rewrite.sql, mappings, base.getParameterObject());
            copyAdditionalParameters(base, scoped);
            if (scopeValue != null) {
                scoped.setAdditionalParameter(SCOPE_PARAM, scopeValue);
            }
            return scoped;
        };
        return buildMappedStatement(ms, scopedSource);
    }

    @SuppressWarnings("unchecked")
    private void copyAdditionalParameters(BoundSql source, BoundSql target) {
        try {
            Field field = BoundSql.class.getDeclaredField("additionalParameters");
            field.setAccessible(true);
            Map<String, Object> additional = (Map<String, Object>) field.get(source);
            if (additional != null) {
                additional.forEach(target::setAdditionalParameter);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("复制数据范围查询参数失败", e);
        }
    }

    private MappedStatement buildMappedStatement(MappedStatement ms, SqlSource sqlSource) {
        MappedStatement.Builder builder = new MappedStatement.Builder(
                ms.getConfiguration(), ms.getId(), sqlSource, ms.getSqlCommandType());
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

    private static final class Segment {
        private boolean fromSeen;
        private boolean whereSeen;
    }

    private static final class Insertion {
        private final int position;
        private final String sql;
        private final boolean bindParameter;

        private Insertion(int position, String sql, boolean bindParameter) {
            this.position = position;
            this.sql = sql;
            this.bindParameter = bindParameter;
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

    private static final class Rewrite {
        private final String sql;
        private final List<Integer> parameterIndexes;

        private Rewrite(String sql, List<Integer> parameterIndexes) {
            this.sql = sql;
            this.parameterIndexes = parameterIndexes;
        }
    }

    /**
     * PostgreSQL varchar 数组绑定。驱动不支持 createArrayOf 时退化为对象绑定。
     */
    private static final class StationArrayTypeHandler extends BaseTypeHandler<String[]> {
        @Override
        public void setNonNullParameter(PreparedStatement ps, int i, String[] parameter, JdbcType jdbcType)
                throws SQLException {
            try {
                Array array = ps.getConnection().createArrayOf("varchar", parameter);
                ps.setArray(i, array);
            } catch (SQLException e) {
                ps.setObject(i, parameter);
            }
        }

        @Override
        public String[] getNullableResult(ResultSet rs, String columnName) throws SQLException {
            return toStringArray(rs.getArray(columnName));
        }

        @Override
        public String[] getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
            return toStringArray(rs.getArray(columnIndex));
        }

        @Override
        public String[] getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
            return toStringArray(cs.getArray(columnIndex));
        }

        private String[] toStringArray(Array array) throws SQLException {
            return array == null ? null : (String[]) array.getArray();
        }
    }
}
