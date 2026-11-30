package com.bixww.auth.oauth.support.handler;

import com.bixww.auth.spi.AuthenticationAuditService;
import com.bixww.auth.spi.LoginAuditRecord;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.oauth.util.WebUtils;
import com.bixww.common.constants.StatusEnum;
import com.bixww.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnExpression("${platform.auth.authorization-server.enabled:false} and '${platform.auth.mode:oauth2}' == 'oauth2'")
public class FormAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthenticationAuditService authenticationAuditService;
    private final RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        UsernamePasswordAuthenticationToken authenticationToken = (UsernamePasswordAuthenticationToken) authentication;
        OauthUser oauthUser = (OauthUser) authenticationToken.getPrincipal();
        LoginAuditRecord auditRecord = new LoginAuditRecord(oauthUser.getId(), oauthUser.getUsername(),
                request.getRemoteAddr(), request.getHeader("User-Agent"), "用户认证", "用户登录",
                request.getRequestURI(), request.getMethod(), "common-auth",
                JsonUtils.objToJson(maskSensitiveParameters(request.getParameterMap())), "LOGIN",
                StatusEnum.SUCCESS.getCode(), null, LocalDateTime.now());
        try {
            authenticationAuditService.saveLoginLog(auditRecord);
        } catch (Exception ex) {
            log.warn("保存登录成功日志失败：{}", ex.getMessage());
        }

        SavedRequest savedRequest = requestCache.getRequest(request, response);
        String targetUrl = savedRequest == null ? "/" : savedRequest.getRedirectUrl();
        if (!isLocalRedirect(targetUrl)) {
            targetUrl = "/";
        }
        response.sendRedirect(targetUrl);
    }

    private Map<String, String[]> maskSensitiveParameters(Map<String, String[]> parameters) {
        Map<String, String[]> masked = new HashMap<>();
        parameters.forEach((name, values) -> {
            String normalizedName = name.toLowerCase(Locale.ROOT);
            boolean sensitive = normalizedName.contains("password")
                    || normalizedName.contains("secret")
                    || normalizedName.endsWith("token")
                    || normalizedName.equals("code");
            masked.put(name, sensitive ? new String[] { "******" } : values);
        });
        return masked;
    }

    private boolean isLocalRedirect(String targetUrl) {
        return StringUtils.hasText(targetUrl) && targetUrl.startsWith("/")
                && !targetUrl.startsWith("//") && !targetUrl.contains("\\");
    }
}
