package com.bixww.auth.adapter;

import com.bixww.auth.spi.OAuthClientDetails;
import com.bixww.auth.spi.OAuthClientDetailsService;
import com.bixww.auth.sys.dto.SysOauthClientDetailsDto;
import com.bixww.auth.sys.service.SysOauthClientDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OAuthClientDetailsAdapter implements OAuthClientDetailsService {

    private final SysOauthClientDetailsService clientDetailsService;

    @Override
    public OAuthClientDetails getByClientId(String clientId) {
        SysOauthClientDetailsDto details = clientDetailsService.getByClientId(clientId);
        if (details == null) {
            return null;
        }
        return new OAuthClientDetails(details.getClientId(), details.getClientSecret(), details.getResourceIds(),
                details.getScope(), details.getAuthorizedGrantTypes(), details.getWebServerRedirectUri(),
                details.getAuthorities(), details.getAccessTokenValidity(), details.getRefreshTokenValidity(),
                details.getAdditionalInformation(), details.getAutoapprove());
    }
}
