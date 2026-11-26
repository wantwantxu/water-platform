package com.bixww.auth.basic.component;

import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.auth.basic.util.JwtTokenUtil;
import com.bixww.secure.service.OauthUser;
import com.bixww.secure.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT登录授权过滤器
 * Basic JWT 模式下使用，将 UserDetails 包装为 OauthUser 作为 principal
 * 以便 SecurityUtils.getUser() 在两种模式下统一返回 OauthUser
 */
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationTokenFilter.class);

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private LoginTokenRedisService loginTokenRedisService;

    @Value("${platform.jwt.tokenHeader}")
    private String tokenHeader;

    @Value("${platform.jwt.tokenHead}")
    private String tokenHead;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String authHeader = request.getHeader(this.tokenHeader);

        if (authHeader != null && authHeader.startsWith(this.tokenHead)) {
            String authToken = authHeader.substring(this.tokenHead.length());

            try {
                // 1. 解析 username
                String username = jwtTokenUtil.getUserNameFromToken(authToken);
                if (username == null) {
                    writeError(response, 401, "TOKEN_INVALID", "Token 无效");
                    return;
                }

                // 2. 校验是否过期
                if (jwtTokenUtil.isTokenExpired(authToken)) {
                    writeError(response, 401, "TOKEN_EXPIRED", "Token 已过期");
                    return;
                }

                // 3. 提取 jti
                String jti = jwtTokenUtil.getJtiFromToken(authToken);

                // 4. Redis 校验（是否被踢下线）
                if (!loginTokenRedisService.isValid(username, jti)) {
                    writeError(response, 401, "TOKEN_KICKED", "账号已在其他地方登录");
                    return;
                }

                // 5. Spring Security 认证
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // 将 UserDetails 包装为 OauthUser，以便 SecurityUtils 统一处理
                    OauthUser oauthUser = SecurityUtils.wrapUserDetails(userDetails);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    oauthUser,
                                    null,
                                    oauthUser.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }

                // 6. 可选：滑动过期（只续 Redis）
                loginTokenRedisService.refreshExpire(
                        username,
                        jwtTokenUtil.getExpiration()
                );

            } catch (Exception e) {
                LOGGER.error("JWT 校验异常", e);
                writeError(response, 401, "TOKEN_ERROR", "Token 校验失败");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private void writeError(HttpServletResponse response,
                            int status,
                            String code,
                            String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"code\":\"" + code + "\",\"message\":\"" + message + "\"}"
        );
    }
}
