package com.bixww.auth.spi;

public record OAuthClientDetails(
        String clientId,
        String clientSecret,
        String resourceIds,
        String scope,
        String authorizedGrantTypes,
        String webServerRedirectUri,
        String authorities,
        Integer accessTokenValidity,
        Integer refreshTokenValidity,
        String additionalInformation,
        String autoapprove) {
}
