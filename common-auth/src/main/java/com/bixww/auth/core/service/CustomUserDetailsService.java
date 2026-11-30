package com.bixww.auth.core.service;

import org.springframework.core.Ordered;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface CustomUserDetailsService extends UserDetailsService, Ordered {

    default boolean support(String clientId, String grantType) {
        return true;
    }

    @Override
    default int getOrder() {
        return 0;
    }

    default UserDetails loadUserByUser(OauthUser oauthUser) {
        return loadUserByUsername(oauthUser.getUsername());
    }
}
