package com.bixww.auth.oauth.config;

import com.bixww.auth.spi.OAuthClientDetailsService;
import com.bixww.auth.oauth.support.CustomeOAuth2AccessTokenGenerator;
import com.bixww.auth.oauth.support.core.CustomeOAuth2TokenCustomizer;
import com.bixww.auth.oauth.support.core.DaoAuthenticationProvider;
import com.bixww.auth.oauth.support.core.FormIdentityLoginConfigurer;
import com.bixww.auth.oauth.support.handler.AuthenticationFailureEventHandler;
import com.bixww.auth.oauth.support.handler.AuthenticationSuccessEventHandler;
import com.bixww.auth.oauth.support.password.OAuth2ResourceOwnerPasswordAuthenticationConverter;
import com.bixww.auth.oauth.support.password.OAuth2ResourceOwnerPasswordAuthenticationProvider;
import com.bixww.auth.oauth.support.sms.OAuth2ResourceOwnerSmsAuthenticationConverter;
import com.bixww.auth.oauth.support.sms.OAuth2ResourceOwnerSmsAuthenticationProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2RefreshTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.web.authentication.*;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 认证服务器配置
 */
@Configuration
@RequiredArgsConstructor
@ConditionalOnExpression("${platform.auth.authorization-server.enabled:false} and '${platform.auth.mode:oauth2}' == 'oauth2'")
public class AuthorizationServerConfiguration {

	private final OAuth2AuthorizationService authorizationService;

	private final OAuthClientDetailsService clientDetailsService;

	@Bean
	public RegisteredClientRepository registeredClientRepository() {
		return new OAuthRegisteredClientRepository(clientDetailsService);
	}

	@Value("${platform.auth.authorization-server.sms.enabled:false}")
	private boolean smsEnabled;

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE)
	public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
		OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();

		http.apply(authorizationServerConfigurer.tokenEndpoint((tokenEndpoint) -> {// 个性化认证授权端点
					tokenEndpoint.accessTokenRequestConverter(accessTokenRequestConverter()) // 注入自定义的授权认证Converter
							.accessTokenResponseHandler(new AuthenticationSuccessEventHandler()) // 登录成功处理器
							.errorResponseHandler(new AuthenticationFailureEventHandler());// 登录失败处理器
				}).clientAuthentication(oAuth2ClientAuthenticationConfigurer -> // 个性化客户端认证
						oAuth2ClientAuthenticationConfigurer.errorResponseHandler(new AuthenticationFailureEventHandler()))// 处理客户端认证异常
				.authorizationEndpoint(authorizationEndpoint -> authorizationEndpoint// 授权码端点个性化confirm页面
						.consentPage(Constants.CUSTOM_CONSENT_PAGE_URI)));

		RequestMatcher endpointsMatcher = new OrRequestMatcher(authorizationServerConfigurer.getEndpointsMatcher(),
				new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/token/**"));
		DefaultSecurityFilterChain securityFilterChain = http.requestMatcher(endpointsMatcher)
				.authorizeRequests(authorizeRequests -> authorizeRequests
						.antMatchers("/token/login", "/token/form").permitAll().anyRequest().authenticated())
				.apply(authorizationServerConfigurer.authorizationService(authorizationService)// redis存储token的实现
						.authorizationServerSettings(AuthorizationServerSettings.builder()
								.build()))
				// 授权码登录的登录页个性化
				.and().apply(new FormIdentityLoginConfigurer()).and().build();

		// 注入自定义授权模式实现
		addCustomOAuth2GrantAuthenticationProvider(http);
		return securityFilterChain;
	}

	/**
	 * 令牌生成规则实现 </br>
	 * client:username:uuid
	 * @return OAuth2TokenGenerator
	 */
	@Bean
	public OAuth2TokenGenerator oAuth2TokenGenerator() {
		CustomeOAuth2AccessTokenGenerator accessTokenGenerator = new CustomeOAuth2AccessTokenGenerator();
		// 注入Token 增加关联用户信息
		accessTokenGenerator.setAccessTokenCustomizer(new CustomeOAuth2TokenCustomizer());
		return new DelegatingOAuth2TokenGenerator(accessTokenGenerator, new OAuth2RefreshTokenGenerator());
	}

	/**
	 * request -> xToken 注入请求转换器
	 * @return DelegatingAuthenticationConverter
	 */
	private AuthenticationConverter accessTokenRequestConverter() {
		List<AuthenticationConverter> converters = new ArrayList<>(Arrays.asList(
				new OAuth2ResourceOwnerPasswordAuthenticationConverter(),
				new OAuth2RefreshTokenAuthenticationConverter(),
				new OAuth2ClientCredentialsAuthenticationConverter(),
				new OAuth2AuthorizationCodeAuthenticationConverter(),
				new OAuth2AuthorizationCodeRequestAuthenticationConverter()));
		if (smsEnabled) {
			converters.add(new OAuth2ResourceOwnerSmsAuthenticationConverter());
		}
		return new DelegatingAuthenticationConverter(converters);
	}

	/**
	 * 注入授权模式实现提供方
	 *
	 * 1. 密码模式 </br>
	 * 2. 短信登录 </br>
	 *
	 */
	@SuppressWarnings("unchecked")
	private void addCustomOAuth2GrantAuthenticationProvider(HttpSecurity http) {
		AuthenticationManager authenticationManager = http.getSharedObject(AuthenticationManager.class);
		OAuth2AuthorizationService authorizationService = http.getSharedObject(OAuth2AuthorizationService.class);

		OAuth2ResourceOwnerPasswordAuthenticationProvider resourceOwnerPasswordAuthenticationProvider = new OAuth2ResourceOwnerPasswordAuthenticationProvider(
				authenticationManager, authorizationService, oAuth2TokenGenerator());

		// 处理 UsernamePasswordAuthenticationToken
		http.authenticationProvider(new DaoAuthenticationProvider());
		// 处理 OAuth2ResourceOwnerPasswordAuthenticationToken
		http.authenticationProvider(resourceOwnerPasswordAuthenticationProvider);
		if (smsEnabled) {
			OAuth2ResourceOwnerSmsAuthenticationProvider resourceOwnerSmsAuthenticationProvider = new OAuth2ResourceOwnerSmsAuthenticationProvider(
					authenticationManager, authorizationService, oAuth2TokenGenerator());
			http.authenticationProvider(resourceOwnerSmsAuthenticationProvider);
		}
	}

}
