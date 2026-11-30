package com.bixww.auth.spi;

public interface OAuthClientDetailsService {

    OAuthClientDetails getByClientId(String clientId);
}
