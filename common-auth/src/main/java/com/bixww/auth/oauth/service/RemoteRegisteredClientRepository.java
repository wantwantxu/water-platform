package com.bixww.auth.oauth.service;

import com.bixww.auth.oauth.config.OAuthRegisteredClientRepository;
import com.bixww.auth.spi.OAuthClientDetailsService;

public class RemoteRegisteredClientRepository extends OAuthRegisteredClientRepository {

    public RemoteRegisteredClientRepository(OAuthClientDetailsService clientDetailsService) {
        super(clientDetailsService);
    }
}
