package com.bixww.auth.adapter;

import com.bixww.auth.core.service.CustomUserDetailsService;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.auth.sys.service.SysUserService;
import com.bixww.auth.sys.service.SysUsersRolesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class UserDetailsAdapter implements CustomUserDetailsService {

    private final SysUserService sysUserService;
    private final SysUsersRolesService sysUsersRolesService;

    @Override
    public UserDetails loadUserByUsername(String username) {
        SysUserDto user = sysUserService.getByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }

        Set<String> authorities = new HashSet<>();
        try {
            authorities.addAll(permissionAuthorities(sysUserService.listResource(user.getId())));
        } catch (Exception ex) {
            log.warn("加载用户菜单权限失败：{}", ex.getMessage());
        }
        try {
            List<SysUsersRoles> userRoles = sysUsersRolesService.listByUserId(user.getId());
            if (userRoles != null) {
                for (SysUsersRoles userRole : userRoles) {
                    if (userRole.getRoleId() != null) {
                        authorities.add("ROLE_" + userRole.getRoleId());
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("加载用户角色失败：{}", ex.getMessage());
        }
        return toUserDetails(user, authorities);
    }

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    static Set<String> permissionAuthorities(List<SysMenuDto> menus) {
        Set<String> authorities = new HashSet<>();
        if (menus != null) {
            for (SysMenuDto menu : menus) {
                if (menu != null && menu.getPermission() != null && !menu.getPermission().isEmpty()) {
                    authorities.add(menu.getPermission());
                }
            }
        }
        return authorities;
    }

    static UserDetails toUserDetails(SysUserDto user, Set<String> authorities) {
        boolean locked = user.getLockout() != null && user.getLockout() == 1;
        return new OauthUser(user.getId(), user.getDeptIds(), user.getUsername(), "{bcrypt}" + user.getPassword(),
                user.getPhone(), user.getDataScope(), true, true, true, !locked,
                AuthorityUtils.createAuthorityList(authorities.toArray(new String[0])));
    }
}
