package com.bixww.business.abac;

import com.bixww.business.abac.engine.DefaultPolicyEvaluator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证 ss_sys_abac_scope 物化链路：版本未变不重建、授权变更按角色增量重算。
 */
class AbacScopeMaterializationTest {

    private JdbcTemplate jdbc;
    private StringRedisTemplate redis;
    private DefaultPolicyEvaluator evaluator;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        redis = mock(StringRedisTemplate.class);
        evaluator = new DefaultPolicyEvaluator(jdbc, redis);
    }

    @Test
    void ensureScopeWritesMaterializedRowsAndBinding() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class), any(Object[].class))).thenReturn(0);
        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class))).thenReturn(null);

        Set<String> stcds = new LinkedHashSet<>(Arrays.asList("A", "B"));
        String scopeKey = evaluator.ensureScope(Collections.singletonList("2"), "v1", stcds);

        assertThat(scopeKey).startsWith("table:");
        verify(jdbc, times(1)).update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", scopeKey.substring(6));
        verify(jdbc, times(1)).batchUpdate(
                eq("INSERT INTO ss_sys_abac_scope (scope_key, stcd) VALUES (?, ?)"), any(List.class));
        verify(jdbc, times(1)).update(
                org.mockito.ArgumentMatchers.contains("INSERT INTO ss_sys_abac_scope_binding"),
                eq(scopeKey.substring(6)), eq("2"), eq("v1"), eq("v1"));
    }

    @Test
    void ensureScopeSkipsRebuildWhenVersionUnchanged() {
        String version = "v1";
        String scopeKey = evaluator.ensureScope(Collections.singletonList("2"), version,
                Collections.singleton("A"));
        String key = scopeKey.substring(6);

        when(jdbc.queryForObject(anyString(), eq(String.class), any(Object[].class))).thenReturn(version);

        String second = evaluator.ensureScope(Collections.singletonList("2"), version,
                Collections.singleton("A"));

        assertThat(second).isEqualTo(scopeKey);
        verify(jdbc, times(1)).update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", key);
    }

    @Test
    void rebuildAffectedScopesOnlyTouchesBindingsContainingRole() {
        when(jdbc.query(anyString(), any(RowMapper.class))).thenReturn(Arrays.asList(
                new String[]{"keyA", "1,2"},
                new String[]{"keyB", "3"}));

        int rebuilt = evaluator.rebuildAffectedScopes("2");

        assertThat(rebuilt).isEqualTo(1);
        verify(jdbc).update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", "keyA");
        verify(jdbc, never()).update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", "keyB");
    }

    @Test
    void rebuildAffectedScopesWithNullRoleRebuildsAll() {
        when(jdbc.query(anyString(), any(RowMapper.class))).thenReturn(Arrays.asList(
                new String[]{"keyA", "1,2"},
                new String[]{"keyB", "3"}));

        int rebuilt = evaluator.rebuildAffectedScopes(null);

        assertThat(rebuilt).isEqualTo(2);
        verify(jdbc, times(1)).update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", "keyA");
        verify(jdbc, times(1)).update("DELETE FROM ss_sys_abac_scope WHERE scope_key = ?", "keyB");
    }

    @Test
    void ensureScopeReturnsNullForEmptyRoles() {
        assertThat(evaluator.ensureScope(Collections.emptyList(), "v1", Collections.singleton("A"))).isNull();
        verify(jdbc, atMost(0)).update(anyString(), any(Object[].class));
    }
}
