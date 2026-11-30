package com.bixww.business.abac.interceptor;

import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.auth.abac.engine.PolicyEvaluator;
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
 * 数据范围过滤器
 *
 * 在每个请求进入时，根据当前用户的角色列表求值 ABAC 策略，
 * 将允许访问的站点编码集合放入 DataScopeContext（ThreadLocal）。
 *
 * DataScopeInterceptor（MyBatis 拦截器）从 DataScopeContext 读取站点集合，
 * 自动为 SQL 追加 WHERE stcd IN (...) 条件。
 *
 * 注意：此类不标注 @Component，由 DataScopeAutoConfiguration 统一注册为 Servlet Filter，
 * 通过构造器注入 PolicyEvaluator。
 */
public class DataScopeFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(DataScopeFilter.class);

    /** 角色权限前缀 */
    private static final String ROLE_PREFIX = "ROLE_";

    private final PolicyEvaluator policyEvaluator;

    /**
     * 构造器注入
     */
    public DataScopeFilter(PolicyEvaluator policyEvaluator) {
        this.policyEvaluator = policyEvaluator;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            // 1. 获取当前用户
            OauthUser user = SecurityUtils.getUser();
            log.debug("DataScopeFilter: user={}, authorities={}", user != null ? user.getUsername() : "null",
                    user != null ? user.getAuthorities() : "null");
            if (user != null) {
                // 2. 检查 dataScope=ALL → 超级管理员，跳过策略求值
                String dataScope = user.getDataScope();
                if ("ALL".equalsIgnoreCase(dataScope)) {
                    log.debug("DataScopeFilter: dataScope=ALL, superAdmin");
                    DataScopeContext.setSuperAdmin(true);
                } else {
                    // 3. 提取角色ID列表
                    List<String> roleIds = extractRoleIds(user);
                    log.debug("DataScopeFilter: roleIds={}", roleIds);
                    if (!roleIds.isEmpty()) {
                        // 4. 求值策略
                        Set<String> allowedStcds = policyEvaluator.evaluate(roleIds);
                        log.debug("DataScopeFilter: allowedStcds={}, size={}", allowedStcds,
                                allowedStcds != null ? allowedStcds.size() : -1);
                        if (allowedStcds == null) {
                            // null 表示超级管理员（策略包含通配符 *）
                            DataScopeContext.setSuperAdmin(true);
                        } else {
                            DataScopeContext.setAllowedStcds(allowedStcds);
                        }
                    } else {
                        // 无角色，无站点权限
                        DataScopeContext.setAllowedStcds(Collections.emptySet());
                    }
                }
            } else {
                DataScopeContext.setAllowedStcds(Collections.emptySet());
            }

            chain.doFilter(request, response);
        } finally {
            // 4. 清理 ThreadLocal，防止内存泄漏
            DataScopeContext.clear();
        }
    }

    /**
     * 从用户权限中提取角色ID列表
     *
     * 权限格式约定：ROLE_{roleId}
     */
    private List<String> extractRoleIds(OauthUser user) {
        return user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith(ROLE_PREFIX))
                .map(auth -> auth.substring(ROLE_PREFIX.length()))
                .collect(Collectors.toList());
    }
}
