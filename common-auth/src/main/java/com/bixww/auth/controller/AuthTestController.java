package com.bixww.auth.controller;

import com.bixww.common.vo.CommonResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鉴权验证测试端点（验证 OAuth2 认证 + @pms 方法级授权）。
 * <ul>
 *   <li>GET /auth/test/echo ：仅需有效 token（验证不透明令牌内省）</li>
 *   <li>GET /auth/test/perm：需权限 auth:test（验证 authorities 已正确灌入；admin 种子含此权限→放行，无权限→403）</li>
 * </ul>
 */
@RestController
@RequestMapping("/auth/test")
public class AuthTestController {

    @GetMapping("/echo")
    public CommonResult<String> echo() {
        return CommonResult.success("ok: authenticated");
    }

    @GetMapping("/perm")
    @PreAuthorize("@pms.hasPermission('auth:test')")
    public CommonResult<String> perm() {
        return CommonResult.success("ok: has permission auth:test");
    }

    @GetMapping("/debug")
    public CommonResult<java.util.Map<String, Object>> debug() {
        java.util.Map<String, Object> info = new java.util.LinkedHashMap<>();
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            info.put("principal", auth.getPrincipal().getClass().getSimpleName());
            info.put("authorities", auth.getAuthorities().stream()
                    .map(a -> a.getAuthority()).collect(java.util.stream.Collectors.toList()));
        } else {
            info.put("auth", "null");
        }
        return CommonResult.success(info);
    }
}
