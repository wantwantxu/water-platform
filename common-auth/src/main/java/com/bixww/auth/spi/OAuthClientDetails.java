package com.bixww.auth.spi;

import java.util.Objects;

public final class OAuthClientDetails {
    private final String clientId;
    private final String clientSecret;
    private final String resourceIds;
    private final String scope;
    private final String authorizedGrantTypes;
    private final String webServerRedirectUri;
    private final String authorities;
    private final Integer accessTokenValidity;
    private final Integer refreshTokenValidity;
    private final String additionalInformation;
    private final String autoapprove;

    public OAuthClientDetails(String clientId, String clientSecret, String resourceIds, String scope,
                              String authorizedGrantTypes, String webServerRedirectUri, String authorities,
                              Integer accessTokenValidity, Integer refreshTokenValidity,
                              String additionalInformation, String autoapprove) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.resourceIds = resourceIds;
        this.scope = scope;
        this.authorizedGrantTypes = authorizedGrantTypes;
        this.webServerRedirectUri = webServerRedirectUri;
        this.authorities = authorities;
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
        this.additionalInformation = additionalInformation;
        this.autoapprove = autoapprove;
    }

    public String clientId() { return clientId; }
    public String clientSecret() { return clientSecret; }
    public String resourceIds() { return resourceIds; }
    public String scope() { return scope; }
    public String authorizedGrantTypes() { return authorizedGrantTypes; }
    public String webServerRedirectUri() { return webServerRedirectUri; }
    public String authorities() { return authorities; }
    public Integer accessTokenValidity() { return accessTokenValidity; }
    public Integer refreshTokenValidity() { return refreshTokenValidity; }
    public String additionalInformation() { return additionalInformation; }
    public String autoapprove() { return autoapprove; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof OAuthClientDetails)) return false;
        OAuthClientDetails that = (OAuthClientDetails) other;
        return Objects.equals(clientId, that.clientId)
                && Objects.equals(clientSecret, that.clientSecret)
                && Objects.equals(resourceIds, that.resourceIds)
                && Objects.equals(scope, that.scope)
                && Objects.equals(authorizedGrantTypes, that.authorizedGrantTypes)
                && Objects.equals(webServerRedirectUri, that.webServerRedirectUri)
                && Objects.equals(authorities, that.authorities)
                && Objects.equals(accessTokenValidity, that.accessTokenValidity)
                && Objects.equals(refreshTokenValidity, that.refreshTokenValidity)
                && Objects.equals(additionalInformation, that.additionalInformation)
                && Objects.equals(autoapprove, that.autoapprove);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clientId, clientSecret, resourceIds, scope, authorizedGrantTypes,
                webServerRedirectUri, authorities, accessTokenValidity, refreshTokenValidity,
                additionalInformation, autoapprove);
    }

    @Override
    public String toString() {
        return "OAuthClientDetails[clientId=" + clientId + ", clientSecret=" + clientSecret
                + ", resourceIds=" + resourceIds + ", scope=" + scope
                + ", authorizedGrantTypes=" + authorizedGrantTypes
                + ", webServerRedirectUri=" + webServerRedirectUri + ", authorities=" + authorities
                + ", accessTokenValidity=" + accessTokenValidity
                + ", refreshTokenValidity=" + refreshTokenValidity
                + ", additionalInformation=" + additionalInformation + ", autoapprove=" + autoapprove + "]";
    }
}
