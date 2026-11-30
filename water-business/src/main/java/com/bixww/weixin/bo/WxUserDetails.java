package com.bixww.weixin.bo;

import com.bixww.weixin.model.WxUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

public class WxUserDetails implements UserDetails {
    private WxUser wxUser;

    public WxUserDetails(WxUser wxUser) {
        this.wxUser = wxUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("**"));
    }

    @Override
    public String getPassword() { return null; }

    @Override
    public String getUsername() { return wxUser.getOpenid(); }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    public WxUser getSysUserDTO() { return wxUser; }
}
