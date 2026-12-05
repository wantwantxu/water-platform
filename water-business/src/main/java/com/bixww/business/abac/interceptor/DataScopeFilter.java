package com.bixww.business.abac.interceptor;

import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.core.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;

import javax.servlet.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据范围过滤器。
 *
 * 只为请求设置懒加载解析器：首次遇到 @DataScope 查询时才求值 ABAC 策略，
 * 同一请求内复用最终作用域；没有站点查询的请求不再承担策略求值成本。
 */
public class DataScopeFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(DataScopeFilter.class);

    private static final String ROLE_PREFIX = "ROLE_";

    private final PolicyEvaluator policyEvaluator;

    public DataScopeFilter(PolicyEvaluator policyEvaluator) {
        this.policyEvaluator = policyEvaluator;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            OauthUser user = SecurityUtils.getUser();
            if (user != null && "ALL".equalsIgnoreCase(user.getDataScope())) {
                DataScopeContext.setSnapshot(DataScopeContext.ScopeSnapshot.all("superadmin"));
            } else {
                List<String> roleIds = user == null ? Collections.emptyList() : extractRoleIds(user);
                DataScopeContext.setResolver(() -> resolve(user, roleIds));
            }
            chain.doFilter(request, response);
        } finally {
            DataScopeContext.clear();
        }
    }

    private DataScopeContext.ScopeSnapshot resolve(OauthUser user, List<String> roleIds) {
        if (roleIds.isEmpty()) {
            log.debug("请求无角色，数据范围为空: user={}", user == null ? "anonymous" : user.getUsername());
            return DataScopeContext.ScopeSnapshot.empty();
        }
        Set<String> allowedStcds = policyEvaluator.evaluate(roleIds);
        String version = policyEvaluator.scopeVersion(roleIds);
        if (allowedStcds == null) {
            return DataScopeContext.ScopeSnapshot.all(version);
        }
        String scopeKey = policyEvaluator.ensureScope(roleIds, version, allowedStcds);
        return DataScopeContext.ScopeSnapshot.of(allowedStcds,
                scopeKey == null ? version : version + "|" + scopeKey);
    }

    private List<String> extractRoleIds(OauthUser user) {
        if (user.getAuthorities() == null) {
            return Collections.emptyList();
        }
        return user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth != null && auth.startsWith(ROLE_PREFIX))
                .map(auth -> auth.substring(ROLE_PREFIX.length()))
                .collect(Collectors.toList());
    }
}
