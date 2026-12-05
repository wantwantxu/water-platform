package com.bixww.business.abac;

import com.bixww.business.abac.config.DataScopeAutoConfiguration;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.business.abac.engine.DefaultPolicyEvaluator;
import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.business.abac.engine.PolicyExpressionParser;
import com.bixww.business.abac.interceptor.DataScopeFilter;
import com.bixww.auth.core.service.OauthUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AbacPolicyEnforcementTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
        DataScopeContext.clear();
    }

    @Test
    void invalidExpressionMustNotBecomeWildcard() {
        assertThatThrownBy(() -> PolicyExpressionParser.parse("type:RR AND"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolicyExpressionParser.parse("invalid"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolicyExpressionParser.parse(" "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolicyExpressionParser.parse("type:RR AND (region_code:420000 OR)"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void parenthesesMustGroupOrExpressionInsideAnd() {
        com.bixww.business.abac.model.PolicyExpression ast =
                PolicyExpressionParser.parse("type:RR AND (region_code:420000 OR type:PP)");

        assertThat(ast.getType()).isEqualTo(com.bixww.business.abac.model.PolicyExpression.ExpressionType.AND);
        assertThat(ast.getChildren()).hasSize(2);
        assertThat(ast.getChildren().get(1).getType())
                .isEqualTo(com.bixww.business.abac.model.PolicyExpression.ExpressionType.OR);
    }

    @Test
    void denyWildcardMustOverrideAllowWildcard() {
        DefaultPolicyEvaluator evaluator = evaluator(policy("ALLOW", "*"), policy("DENY", "*"));

        assertThat(evaluator.evaluate(Collections.singletonList("2"))).isEmpty();
    }

    @Test
    void invalidPolicyMustFailClosed() {
        DefaultPolicyEvaluator evaluator = evaluator(policy("ALLOW", "type:RR OR"));

        assertThat(evaluator.evaluate(Collections.singletonList("2"))).isEmpty();
    }

    @Test
    void conditionValuesMustBeBoundAsSqlParameters() {
        DefaultPolicyEvaluator evaluator = evaluator(policy("ALLOW", "region_code:A'OR'1'='1"));
        when(redis.opsForValue().get(anyString())).thenReturn(null);
        doReturn(Collections.singletonList("60105000"))
                .when(jdbc).queryForList(anyString(), any(Object[].class), eq(String.class));

        assertThat(evaluator.evaluate(Collections.singletonList("2")))
                .containsExactly("60105000");
        org.mockito.ArgumentCaptor<Object[]> args = org.mockito.ArgumentCaptor.forClass(Object[].class);
        org.mockito.Mockito.verify(jdbc).queryForList(
                eq("SELECT stcd FROM st_stbprp_b WHERE addvcd = ?"), args.capture(), eq(String.class));
        assertThat(args.getValue()).containsExactly("A'OR'1'='1");
    }

    @Test
    void allowWildcardWithDenyConditionMustExcludeDeniedStations() {
        DefaultPolicyEvaluator evaluator = evaluator(policy("ALLOW", "*"), policy("DENY", "type:RR"));
        when(redis.opsForValue().get(anyString())).thenReturn(null);
        doReturn(Collections.singletonList("60105100"))
                .when(jdbc).queryForList(eq("SELECT stcd FROM st_stbprp_b WHERE NOT (sttp = ?)"),
                        any(Object[].class), eq(String.class));

        assertThat(evaluator.evaluate(Collections.singletonList("2")))
                .containsExactly("60105100");
        org.mockito.ArgumentCaptor<Object[]> args = org.mockito.ArgumentCaptor.forClass(Object[].class);
        org.mockito.Mockito.verify(jdbc).queryForList(
                eq("SELECT stcd FROM st_stbprp_b WHERE NOT (sttp = ?)"), args.capture(), eq(String.class));
        assertThat(args.getValue()).containsExactly("RR");
    }

    @Test
    void filterMustRunAfterSpringSecurity() {
        FilterRegistrationBean<DataScopeFilter> registration = new DataScopeAutoConfiguration()
                .dataScopeFilter(mock(PolicyEvaluator.class));

        assertThat(registration.getOrder()).isEqualTo(-50);
    }

    @Test
    void requestMustReceiveEmptyScopeWhenUserHasNoRole() throws Exception {
        PolicyEvaluator evaluator = mock(PolicyEvaluator.class);
        OauthUser user = new OauthUser("3", Collections.emptyList(), "reader", "password", null,
                true, true, true, true, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));

        new DataScopeFilter(evaluator).doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
                (request, response) -> assertThat(DataScopeContext.getAllowedStcds()).isEmpty());

        org.mockito.Mockito.verifyNoInteractions(evaluator);
        assertThat(DataScopeContext.getAllowedStcds()).isNull();
    }

    @Test
    void requestMustReceiveEvaluatedStationScope() throws Exception {
        PolicyEvaluator evaluator = mock(PolicyEvaluator.class);
        Set<String> stations = Collections.singleton("60105000");
        when(evaluator.evaluate(Collections.singletonList("2"))).thenReturn(stations);
        OauthUser user = new OauthUser("3", Collections.emptyList(), "reader", "password", null,
                true, true, true, true, AuthorityUtils.createAuthorityList("ROLE_2"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));

        new DataScopeFilter(evaluator).doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
                (request, response) -> assertThat(DataScopeContext.getAllowedStcds()).containsExactly("60105000"));
    }

    private JdbcTemplate jdbc;
    private StringRedisTemplate redis;

    private DefaultPolicyEvaluator evaluator(Map<String, Object>... policies) {
        jdbc = mock(JdbcTemplate.class);
        redis = mock(StringRedisTemplate.class);
        ListOperations<String, String> listOperations = mock(ListOperations.class);
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
        when(redis.opsForList()).thenReturn(listOperations);
        when(redis.opsForValue()).thenReturn(valueOperations);
        when(listOperations.range(eq("abac:policy:2"), eq(0L), eq(-1L))).thenReturn(Collections.emptyList());
        List<Map<String, Object>> rows = Arrays.stream(policies)
                .map(policy -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("expression", policy.get("expression"));
                    row.put("effect", policy.get("effect"));
                    return row;
                })
                .collect(java.util.stream.Collectors.toList());
        doReturn(rows).when(jdbc).queryForList(anyString(), eq("2"));
        return new DefaultPolicyEvaluator(jdbc, redis);
    }

    private Map<String, Object> policy(String effect, String expression) {
        Map<String, Object> policy = new HashMap<>();
        policy.put("effect", effect);
        policy.put("expression", expression);
        return policy;
    }
}
