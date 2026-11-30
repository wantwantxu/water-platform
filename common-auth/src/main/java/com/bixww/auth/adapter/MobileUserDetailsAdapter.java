package com.bixww.auth.adapter;

import com.bixww.auth.oauth.config.Constants;
import com.bixww.auth.core.service.CustomUserDetailsService;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class MobileUserDetailsAdapter implements CustomUserDetailsService {

    private final SysUserService sysUserService;

    @Override
    public UserDetails loadUserByUsername(String phone) {
        SysUserDto user = sysUserService.getByMobile(phone);
        if (user == null) {
            throw new UsernameNotFoundException("手机号未注册");
        }
        Set<String> authorities = new HashSet<>();
        try {
            authorities.addAll(UserDetailsAdapter.permissionAuthorities(sysUserService.listResource(user.getId())));
        } catch (Exception ex) {
            log.warn("加载用户菜单权限失败：{}", ex.getMessage());
        }
        return UserDetailsAdapter.toUserDetails(user, authorities);
    }

    @Override
    public UserDetails loadUserByUser(OauthUser oauthUser) {
        return loadUserByUsername(oauthUser.getPhone());
    }

    @Override
    public boolean support(String clientId, String grantType) {
        return Constants.APP.equals(grantType);
    }
}
