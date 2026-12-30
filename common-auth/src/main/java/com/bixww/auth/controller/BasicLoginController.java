package com.bixww.auth.controller;

import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.auth.basic.util.JwtTokenUtil;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.spi.AuthenticationAuditService;
import com.bixww.auth.spi.LoginAuditRecord;
import com.bixww.auth.sys.dto.SysLoginParam;
import com.bixww.common.constants.StatusEnum;
import com.bixww.common.util.JsonUtils;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Api(tags = "common-auth 单应用登录")
@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "platform.auth.mode", havingValue = "basic")
@RequestMapping("/auth")
public class BasicLoginController {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final LoginTokenRedisService loginTokenRedisService;
    private final AuthenticationAuditService authenticationAuditService;

    @ApiOperation("账号密码登录")
    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@Valid @RequestBody SysLoginParam param, HttpServletRequest request) {
        String username = param.getUsername().trim();
        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            saveAuditLog(request, username, null, "账号密码登录", "LOGIN", StatusEnum.FAILURE.getCode(), "用户名或密码错误");
            return CommonResult.failed(401, "用户名或密码错误");
        }
        if (!user.isEnabled() || !user.isAccountNonLocked() || !user.isAccountNonExpired()
                || !user.isCredentialsNonExpired() || !passwordEncoder.matches(param.getPassword(), user.getPassword())) {
            saveAuditLog(request, username, resolveUserId(user), "账号密码登录", "LOGIN", StatusEnum.FAILURE.getCode(), "用户名或密码错误");
            return CommonResult.failed(401, "用户名或密码错误");
        }

        String token = jwtTokenUtil.generateToken(user);
        String jti = jwtTokenUtil.getJtiFromToken(token);
        loginTokenRedisService.save(user.getUsername(), jti, jwtTokenUtil.getExpiration());
        saveAuditLog(request, user.getUsername(), resolveUserId(user), "账号密码登录", "LOGIN", StatusEnum.SUCCESS.getCode(), null);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("accessToken", token);
        result.put("tokenType", jwtTokenUtil.getTokenHead().trim());
        result.put("expiresIn", jwtTokenUtil.getExpiration());
        return CommonResult.success(result);
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public CommonResult<Void> logout(HttpServletRequest request) {
        UserDetails user = (UserDetails) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        loginTokenRedisService.remove(user.getUsername());
        saveAuditLog(request, user.getUsername(), resolveUserId(user), "退出登录", "LOGOUT", StatusEnum.SUCCESS.getCode(), null);
        return CommonResult.success();
    }

    private String resolveUserId(UserDetails user) {
        if (user instanceof OauthUser) {
            return ((OauthUser) user).getId();
        }
        return null;
    }

    private void saveAuditLog(HttpServletRequest request, String username, String userId, String operation,
                              String logType, String status, String errorMsg) {
        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("username", username);
            params.put("password", "******");
            LoginAuditRecord record = new LoginAuditRecord(
                    userId,
                    username,
                    resolveClientIp(request),
                    request.getHeader("User-Agent"),
                    "用户认证",
                    operation,
                    request.getRequestURI(),
                    request.getMethod(),
                    getClass().getSimpleName() + "." + ("LOGOUT".equals(logType) ? "logout" : "login"),
                    JsonUtils.objToJson(params),
                    logType,
                    status,
                    errorMsg,
                    LocalDateTime.now());
            authenticationAuditService.saveLoginLog(record);
        } catch (Exception ex) {
            log.warn("保存认证日志失败：{}", ex.getMessage());
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }
}
