package com.bixww.auth.controller;

import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.auth.basic.util.JwtTokenUtil;
import com.bixww.auth.sys.dto.SysLoginParam;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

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

    @ApiOperation("账号密码登录")
    @PostMapping("/login")
    public CommonResult<Map<String, Object>> login(@Valid @RequestBody SysLoginParam param) {
        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(param.getUsername().trim());
        } catch (UsernameNotFoundException e) {
            return CommonResult.failed(401, "用户名或密码错误");
        }
        if (!user.isEnabled() || !user.isAccountNonLocked() || !user.isAccountNonExpired()
                || !user.isCredentialsNonExpired() || !passwordEncoder.matches(param.getPassword(), user.getPassword())) {
            return CommonResult.failed(401, "用户名或密码错误");
        }

        String token = jwtTokenUtil.generateToken(user);
        String jti = jwtTokenUtil.getJtiFromToken(token);
        loginTokenRedisService.save(user.getUsername(), jti, jwtTokenUtil.getExpiration());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("accessToken", token);
        result.put("tokenType", jwtTokenUtil.getTokenHead().trim());
        result.put("expiresIn", jwtTokenUtil.getExpiration());
        return CommonResult.success(result);
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public CommonResult<Void> logout() {
        UserDetails user = (UserDetails) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        loginTokenRedisService.remove(user.getUsername());
        return CommonResult.success();
    }
}
