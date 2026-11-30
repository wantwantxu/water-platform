package com.bixww.auth.sys.bo;

import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.dto.SysUserDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 后台用户认证主体，封装 SysUserDto + 菜单权限。
 *
 * 作为 Spring Security 的认证 Principal，实现 {@link UserDetails}。
 *
 * @author water-platform
 */
public class AdminUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final SysUserDto sysUserDTO;

    private final List<SysMenuDto> menuList;

    public AdminUserDetails(SysUserDto sysUserDTO, List<SysMenuDto> menuList) {
        this.sysUserDTO = sysUserDTO;
        this.menuList = menuList != null ? menuList : new ArrayList<>();
    }

    public SysUserDto getSysUserDTO() {
        return sysUserDTO;
    }

    public List<SysMenuDto> getMenuList() {
        return menuList;
    }

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // 将菜单权限编码作为 GrantedAuthority（菜单的 permission 字段）
        for (SysMenuDto menu : menuList) {
            String permission = menu.getPermission();
            if (permission != null && !permission.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(permission));
            }
        }
        return authorities;
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return sysUserDTO != null ? sysUserDTO.getPassword() : null;
    }

    @Override
    public String getUsername() {
        return sysUserDTO != null ? sysUserDTO.getUsername() : null;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        // lockout 为 1 表示锁定
        return sysUserDTO == null || (sysUserDTO.getLockout() == null || sysUserDTO.getLockout() == 0);
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isEnabled() {
        // status 为 1 表示启用
        return sysUserDTO != null && sysUserDTO.getStatus() != null && sysUserDTO.getStatus() == 1;
    }
}
