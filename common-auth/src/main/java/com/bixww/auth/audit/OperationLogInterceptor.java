package com.bixww.auth.audit;

import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.sys.model.SsSysOperationLog;
import com.bixww.auth.sys.service.SsSysOperationLogService;
import com.bixww.common.constants.StatusEnum;
import com.bixww.common.util.JsonUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 操作日志拦截器：记录非 GET 的接口调用（新增/修改/删除等），登录/退出由登录接口单独记录。
 */
@Slf4j
@Component
public class OperationLogInterceptor implements HandlerInterceptor {

    private static final String START_TIME_ATTR = OperationLogInterceptor.class.getName() + ".START_TIME";
    private static final String USERNAME_ATTR = OperationLogInterceptor.class.getName() + ".USERNAME";
    private static final String USER_ID_ATTR = OperationLogInterceptor.class.getName() + ".USER_ID";
    private static final int MAX_TEXT_LENGTH = 2000;

    @Autowired
    private SsSysOperationLogService operationLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    UserDetails userDetails = (UserDetails) principal;
                    request.setAttribute(USERNAME_ATTR, userDetails.getUsername());
                    if (principal instanceof OauthUser) {
                        request.setAttribute(USER_ID_ATTR, ((OauthUser) principal).getId());
                    }
                } else if (principal != null && !"anonymousUser".equals(principal)) {
                    request.setAttribute(USERNAME_ATTR, String.valueOf(principal));
                }
            }
        } catch (Exception ignored) {
            // 记录日志失败不影响业务请求
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        try {
            String method = request.getMethod();
            if ("GET".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)) {
                return;
            }
            String uri = request.getRequestURI();
            if (uri == null || uri.startsWith("/auth/")) {
                return;
            }
            if (!(handler instanceof HandlerMethod)) {
                return;
            }

            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Object startAttr = request.getAttribute(START_TIME_ATTR);
            long costTimeMs = startAttr instanceof Long ? System.currentTimeMillis() - (Long) startAttr : 0L;

            SsSysOperationLog operationLog = new SsSysOperationLog();
            operationLog.setUserId((String) request.getAttribute(USER_ID_ATTR));
            operationLog.setUsername((String) request.getAttribute(USERNAME_ATTR));
            operationLog.setIpAddress(resolveClientIp(request));
            operationLog.setUserAgent(truncate(request.getHeader("User-Agent"), MAX_TEXT_LENGTH));
            operationLog.setModule(resolveModule(handlerMethod));
            operationLog.setOperation(resolveOperation(handlerMethod));
            operationLog.setRequestUri(truncate(uri, 255));
            operationLog.setRequestMethod(method.toUpperCase(Locale.ROOT));
            operationLog.setClassMethod(truncate(handlerMethod.getBeanType().getSimpleName() + "." + handlerMethod.getMethod().getName(), 255));
            operationLog.setRequestParams(truncate(buildRequestParams(request), MAX_TEXT_LENGTH));
            operationLog.setLogType(resolveLogType(method, operationLog.getOperation()));
            boolean failed = ex != null || response.getStatus() >= 400;
            operationLog.setStatus(failed ? StatusEnum.FAILURE.getCode() : StatusEnum.SUCCESS.getCode());
            if (ex != null) {
                operationLog.setErrorMsg(truncate(ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage(), MAX_TEXT_LENGTH));
            }
            operationLog.setCostTimeMs(costTimeMs);
            operationLog.setCreateTime(LocalDateTime.now());

            operationLogService.save(operationLog);
        } catch (Exception saveEx) {
            log.warn("保存操作日志失败：{}", saveEx.getMessage());
        }
    }

    private String resolveModule(HandlerMethod handlerMethod) {
        Api api = handlerMethod.getBeanType().getAnnotation(Api.class);
        if (api != null) {
            if (StringUtils.hasText(api.description())) {
                return api.description();
            }
            if (api.tags() != null && api.tags().length > 0 && StringUtils.hasText(api.tags()[0])) {
                return api.tags()[0];
            }
        }
        return handlerMethod.getBeanType().getSimpleName();
    }

    private String resolveOperation(HandlerMethod handlerMethod) {
        ApiOperation operation = handlerMethod.getMethodAnnotation(ApiOperation.class);
        if (operation != null && StringUtils.hasText(operation.value())) {
            return operation.value();
        }
        if (operation != null && StringUtils.hasText(operation.notes())) {
            return operation.notes();
        }
        return handlerMethod.getMethod().getName();
    }

    private String resolveLogType(String method, String operation) {
        String op = operation == null ? "" : operation;
        if (op.contains("删除") || op.contains("移除")) {
            return "DELETE";
        }
        if (op.contains("新增") || op.contains("添加") || op.contains("创建")) {
            return "CREATE";
        }
        if (op.contains("修改") || op.contains("更新") || op.contains("编辑") || op.contains("分配") || op.contains("配置")) {
            return "UPDATE";
        }
        if ("DELETE".equalsIgnoreCase(method)) {
            return "DELETE";
        }
        if ("PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
            return "UPDATE";
        }
        return "CREATE";
    }

    private String buildRequestParams(HttpServletRequest request) {
        Map<String, String> params = new LinkedHashMap<>();
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (parameterMap != null) {
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String key = entry.getKey();
                String[] values = entry.getValue();
                if (isSensitive(key)) {
                    params.put(key, "******");
                } else {
                    params.put(key, values == null ? "" : String.join(",", values));
                }
            }
        }
        if (params.isEmpty()) {
            return null;
        }
        return JsonUtils.objToJson(params);
    }

    private boolean isSensitive(String key) {
        if (key == null) {
            return false;
        }
        String normalized = key.toLowerCase(Locale.ROOT);
        return normalized.contains("password") || normalized.contains("secret")
                || normalized.contains("token") || normalized.equals("code");
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            int comma = forwarded.indexOf(',');
            return truncate((comma > 0 ? forwarded.substring(0, comma) : forwarded).trim(), 64);
        }
        return truncate(request.getRemoteAddr(), 64);
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
