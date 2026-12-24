package com.bixww.hydrolink;

import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.hydrolink.dao.HydroAuthDao;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 按钮级权限校验。超级管理员（dataScope=ALL）放行，其余按角色菜单 permission 判断。
 */
@Component
public class HydroAuth {

    private final HydroAuthDao mapper;

    public HydroAuth(HydroAuthDao mapper) {
        this.mapper = mapper;
    }

    public boolean hasPermission(String permission) {
        if (!StringUtils.hasText(permission)) {
            return true;
        }
        OauthUser user = SecurityUtils.getUser();
        if (user == null) {
            return false;
        }
        if ("ALL".equalsIgnoreCase(user.getDataScope())) {
            return true;
        }
        return mapper.countUserPermission(user.getId(), permission) > 0;
    }

    public void require(String permission) {
        if (!hasPermission(permission)) {
            throw new SecurityException("无操作权限: " + permission);
        }
    }
}
