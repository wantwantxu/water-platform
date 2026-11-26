package com.bixww.secure.service;

import com.bixww.auth.oauth.config.OAuthRegisteredClientRepository;
import com.bixww.auth.spi.OAuthClientDetailsService;

public class RemoteRegisteredClientRepository extends OAuthRegisteredClientRepository {

    public RemoteRegisteredClientRepository(OAuthClientDetailsService clientDetailsService) {
        super(clientDetailsService);
    }
}
