package com.bixww.auth.oauth.support.handler;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.HttpUtil;
import com.bixww.auth.spi.AuthenticationAuditService;
import com.bixww.auth.spi.LoginAuditRecord;
import com.bixww.xcommon.constants.StatusEnum;
import com.bixww.xcommon.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnExpression("${platform.auth.authorization-server.enabled:false} and '${platform.auth.mode:oauth2}' == 'oauth2'")
public class FormAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final AuthenticationAuditService authenticationAuditService;

    @Override
    @SneakyThrows
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) {
        String username = request.getParameter(OAuth2ParameterNames.USERNAME);
        String status = StatusEnum.FAILURE.getCode();
        LoginAuditRecord auditRecord = new LoginAuditRecord(null, username, request.getRemoteAddr(),
                request.getHeader("User-Agent"), "用户认证", "用户登录", request.getRequestURI(),
                request.getMethod(), "auth-oauth",
                JsonUtils.objToJson(maskSensitiveParameters(request.getParameterMap())), "LOGIN",
                status, exception.getMessage(), LocalDateTime.now());
        authenticationAuditService.saveLoginLog(auditRecord);

        int failCount = authenticationAuditService.countLoginFailures(username, status);
        log.info("用户 {} 当天登录失败次数：{}", username, failCount);
        if (failCount >= 5) {
            authenticationAuditService.lockUser(username);
            log.warn("用户 {} 登录失败次数达到 5，账号已被锁定", username);
        }

        String url = HttpUtil.encodeParams(String.format("/token/login?error=%s", exception.getMessage()),
                CharsetUtil.CHARSET_UTF_8);
        response.sendRedirect(url);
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
}
