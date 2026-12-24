package com.bixww.business.abac;

import com.bixww.business.abac.interceptor.DataScopeInterceptor;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DataScopeInterceptorTest {

    private final DataScopeInterceptor interceptor = new DataScopeInterceptor();
    private final Set<String> stations = new LinkedHashSet<>(Arrays.asList("60105000", "60105100"));

    @Test
    void shouldInjectBeforeOuterOrderByOnly() throws Exception {
        String sql = scope("SELECT * FROM st_river_r WHERE name = 'ORDER BY' ORDER BY tm DESC");

        assertThat(sql).contains("WHERE name = 'ORDER BY' AND stcd IN ('60105000','60105100') ORDER BY tm DESC");
        assertThat(sql).containsOnlyOnce("stcd IN");
    }

    @Test
    void shouldIgnoreWindowOrderBy() throws Exception {
        String sql = scope("SELECT ROW_NUMBER() OVER (ORDER BY tm DESC) rn FROM st_river_r WHERE z > 0");

        assertThat(sql).contains("ROW_NUMBER() OVER (ORDER BY tm DESC)");
        assertThat(sql).contains("WHERE z > 0 AND stcd IN ('60105000','60105100')");
    }

    @Test
    void shouldInjectIntoMainQueryInsteadOfCte() throws Exception {
        String sql = scope("WITH latest AS (SELECT stcd, MAX(tm) tm FROM st_river_r GROUP BY stcd) "
                + "SELECT * FROM latest WHERE tm > 0 ORDER BY tm");

        assertThat(sql).contains("MAX(tm) tm FROM st_river_r GROUP BY stcd");
        assertThat(sql).contains("SELECT * FROM latest WHERE tm > 0 AND stcd IN ('60105000','60105100') ORDER BY tm");
    }

    @Test
    void shouldInjectIntoOuterQueryInsteadOfInnerUnion() throws Exception {
        String sql = scope("SELECT * FROM (SELECT stcd FROM st_river_r UNION ALL SELECT stcd FROM st_river_r) u "
                + "WHERE stcd IS NOT NULL ORDER BY stcd");

        assertThat(sql).contains("UNION ALL SELECT stcd FROM st_river_r) u WHERE stcd IS NOT NULL"
                + " AND stcd IN ('60105000','60105100') ORDER BY stcd");
    }

    @Test
    void shouldScopeEveryTopLevelUnionBranch() throws Exception {
        String sql = scope("SELECT stcd FROM st_river_r UNION ALL SELECT stcd FROM st_river_r");

        assertThat(sql).contains("FROM st_river_r WHERE stcd IN ('60105000','60105100') UNION ALL");
        assertThat(sql).endsWith("SELECT stcd FROM st_river_r WHERE stcd IN ('60105000','60105100')");
    }

    @Test
    void shouldFailClosedForUnsupportedQueryShape() {
        assertThatThrownBy(() -> scope("SELECT 1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("不支持");
    }

    @Test
    void shouldBindStationsAsSingleArrayParameter() throws Exception {
        Object rewrite = rewrite("SELECT * FROM st_river_r WHERE a = ? ORDER BY tm", true, false, false);

        assertThat(sqlOf(rewrite)).contains("WHERE a = ? AND stcd = ANY(?) ORDER BY tm");
        assertThat(parameterIndexesOf(rewrite)).containsExactly(1);
    }

    @Test
    void shouldUseScopeTableSemiJoinForLargeScope() throws Exception {
        Object rewrite = rewrite("SELECT * FROM st_river_r WHERE a = ?", false, false, true);

        assertThat(sqlOf(rewrite)).contains("IN (SELECT abac_scope.stcd FROM ss_sys_abac_scope abac_scope");
        assertThat(parameterIndexesOf(rewrite)).containsExactly(1);
    }

    @Test
    void shouldInjectFalseInsteadOfReturningEmptyList() throws Exception {
        Object rewrite = rewrite("SELECT COUNT(*) FROM st_river_r", false, true, false);

        assertThat(sqlOf(rewrite)).contains("WHERE 1 = 0");
        assertThat(parameterIndexesOf(rewrite)).isEmpty();
    }

    private Object rewrite(String sql, boolean bindArray, boolean denyAll, boolean tableMode)
            throws Exception {
        Method method = DataScopeInterceptor.class.getDeclaredMethod("buildRewrite",
                String.class, String.class, Set.class, boolean.class, boolean.class, boolean.class);
        method.setAccessible(true);
        try {
            return method.invoke(interceptor, sql, "stcd", stations, bindArray, denyAll, tableMode);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception) {
                throw (Exception) e.getCause();
            }
            throw e;
        }
    }

    private String sqlOf(Object rewrite) throws Exception {
        java.lang.reflect.Field field = rewrite.getClass().getDeclaredField("sql");
        field.setAccessible(true);
        return ((String) field.get(rewrite)).replaceAll("\\s+", " ").trim();
    }

    @SuppressWarnings("unchecked")
    private java.util.List<Integer> parameterIndexesOf(Object rewrite) throws Exception {
        java.lang.reflect.Field field = rewrite.getClass().getDeclaredField("parameterIndexes");
        field.setAccessible(true);
        return (java.util.List<Integer>) field.get(rewrite);
    }

    private String scope(String sql) throws Exception {
        Method method = DataScopeInterceptor.class.getDeclaredMethod(
                "buildDataScopeSql", String.class, String.class, Set.class);
        method.setAccessible(true);
        try {
            return ((String) method.invoke(interceptor, sql, "stcd", stations)).replaceAll("\\s+", " ").trim();
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception) {
                throw (Exception) e.getCause();
            }
            throw e;
        }
    }
}
