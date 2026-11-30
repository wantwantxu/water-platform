package com.bixww.auth.oauth.config;

import com.bixww.auth.spi.OAuthClientDetails;
import com.bixww.auth.spi.OAuthClientDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class OAuthRegisteredClientRepository implements RegisteredClientRepository {

    private static final Set<String> SUPPORTED_GRANT_TYPES = new HashSet<>(Arrays.asList(
            AuthorizationGrantType.AUTHORIZATION_CODE.getValue(),
            AuthorizationGrantType.CLIENT_CREDENTIALS.getValue(),
            AuthorizationGrantType.PASSWORD.getValue(),
            AuthorizationGrantType.REFRESH_TOKEN.getValue()));

    private final OAuthClientDetailsService clientDetailsService;

    public OAuthRegisteredClientRepository(OAuthClientDetailsService clientDetailsService) {
        this.clientDetailsService = clientDetailsService;
    }

    @Override
    public void save(RegisteredClient registeredClient) {
        throw new UnsupportedOperationException("OAuth2 客户端由业务配置表统一维护");
    }

    @Override
    public RegisteredClient findById(String id) {
        return findByClientId(id);
    }

    @Override
    public RegisteredClient findByClientId(String clientId) {
        OAuthClientDetails details = clientDetailsService.getByClientId(clientId);
        return details == null ? null : toRegisteredClient(details);
    }

    private RegisteredClient toRegisteredClient(OAuthClientDetails details) {
        Set<AuthorizationGrantType> grantTypes = new HashSet<>();
        StringUtils.commaDelimitedListToSet(details.authorizedGrantTypes()).stream()
                .filter(SUPPORTED_GRANT_TYPES::contains)
                .map(AuthorizationGrantType::new)
                .forEach(grantTypes::add);
        Assert.notEmpty(grantTypes, "OAuth2 客户端未配置支持的授权模式");

        RegisteredClient.Builder builder = RegisteredClient.withId(details.clientId())
                .clientId(details.clientId())
                .clientSecret(details.clientSecret())
                .clientAuthenticationMethods(methods -> methods.addAll(Arrays.asList(
                        ClientAuthenticationMethod.CLIENT_SECRET_BASIC,
                        ClientAuthenticationMethod.CLIENT_SECRET_POST)))
                .authorizationGrantTypes(types -> types.addAll(grantTypes))
                .scopes(scopes -> scopes.addAll(StringUtils.commaDelimitedListToSet(details.scope())))
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(false)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                        .accessTokenTimeToLive(duration(details.accessTokenValidity(), Duration.ofHours(1)))
                        .refreshTokenTimeToLive(duration(details.refreshTokenValidity(), Duration.ofDays(30)))
                        .build());
        if (StringUtils.hasText(details.clientSecret())) {
            builder.clientSecret(details.clientSecret().startsWith("{")
                    ? details.clientSecret()
                    : PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(details.clientSecret()));
        }
        StringUtils.commaDelimitedListToSet(details.webServerRedirectUri())
                .forEach(builder::redirectUri);
        return builder.build();
    }

    private Duration duration(Integer seconds, Duration defaultValue) {
        return seconds != null && seconds > 0 ? Duration.ofSeconds(seconds) : defaultValue;
    }
}
