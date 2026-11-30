package com.bixww.business.integration;

import com.bixww.auth.oauth.config.OAuthRegisteredClientRepository;
import com.bixww.auth.spi.OAuthClientDetails;
import com.bixww.auth.spi.OAuthClientDetailsService;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.common.vo.CommonResult;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MergedModulesCompatibilityTest {

    @Test
    void shouldConvertLocalOauthClientConfiguration() {
        OAuthClientDetailsService service = mock(OAuthClientDetailsService.class);
        OAuthClientDetails details = new OAuthClientDetails("portal", "{noop}secret", null,
                "read,write", "password,refresh_token,app", null, null, 60, 120, null, null);
        when(service.getByClientId("portal")).thenReturn(details);

        OAuthRegisteredClientRepository repository = new OAuthRegisteredClientRepository(service);
        RegisteredClient client = repository.findByClientId("portal");

        assertThat(client).isNotNull();
        assertThat(client.getClientId()).isEqualTo("portal");
        assertThat(client.getAuthorizationGrantTypes()).containsExactlyInAnyOrder(
                AuthorizationGrantType.PASSWORD, AuthorizationGrantType.REFRESH_TOKEN);
        assertThat(client.getScopes()).containsExactlyInAnyOrder("read", "write");
        assertThat(client.getTokenSettings().getAccessTokenTimeToLive()).isEqualTo(Duration.ofSeconds(60));
        assertThat(client.getTokenSettings().getRefreshTokenTimeToLive()).isEqualTo(Duration.ofSeconds(120));
        assertThat(client.getTokenSettings().getAccessTokenFormat()).isEqualTo(OAuth2TokenFormat.REFERENCE);
        assertThat(client.getClientSettings().isRequireProofKey()).isFalse();
        assertThat(PasswordEncoderFactories.createDelegatingPasswordEncoder().matches("secret", client.getClientSecret()))
                .isTrue();
    }

    @Test
    void shouldPreserveGenericResponseAndQueryWrapperChaining() {
        CommonResult<Integer> failure = CommonResult.failed(400, "bad request", "detail");
        assertThat(failure.getResult()).isNull();
        assertThat(failure.getCode()).isEqualTo(400);

        QueryWrapperX<Object> wrapper = new QueryWrapperX<Object>()
                .eqIfPresent("status", 1)
                .like(true, "name", "test")
                .eqIfPresent("code", "001");
        assertThat(wrapper.getSqlSegment()).contains("status", "name", "code");
    }

    @Test
    void shouldPreserveWarnTypeHelperMethods() {
        assertThat(WarnTypeEnum.requiresMeasuredAndThreshold(WarnTypeEnum.Type.WATER_OVER.getCode())).isTrue();
        assertThat(WarnTypeEnum.requiresMeasuredAndThreshold(WarnTypeEnum.Type.PERIODIC_MISSING.getCode())).isFalse();
        assertThat(WarnTypeEnum.toTemplateKey("water_overThreshold")).isEqualTo("WATER_OVER");
    }

}
