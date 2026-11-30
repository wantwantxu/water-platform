package com.bixww.auth.oauth.config;

import cn.hutool.core.util.ArrayUtil;
import com.bixww.auth.oauth.component.BearerTokenExtractor;
import com.bixww.auth.oauth.component.ResourceAuthExceptionEntryPoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author lengleng
 * @date 2022-06-04
 *
 * 资源服务器认证授权配置（OAuth2 模式）
 * 当 platform.auth.mode=oauth2 或未配置时激活
 *
 * @EnableGlobalMethodSecurity 从 @EnableResourceServer 迁移至此，
 * 由 @ConditionalOnProperty 条件控制，避免与 Spring Boot 自动配置重复注册。
 */
@Slf4j
@RequiredArgsConstructor
@EnableGlobalMethodSecurity(prePostEnabled = true)
@ConditionalOnProperty(name = "platform.auth.mode", havingValue = "oauth2", matchIfMissing = true)
public class ResourceServerConfiguration {

	protected final ResourceAuthExceptionEntryPoint resourceAuthExceptionEntryPoint;

	private final PermitAllUrlProperties permitAllUrl;

	private final BearerTokenExtractor bearerTokenExtractor;

	private final OpaqueTokenIntrospector customOpaqueTokenIntrospector;

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE + 1)
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.authorizeRequests(authorizeRequests -> authorizeRequests
				.antMatchers(ArrayUtil.toArray(permitAllUrl.getUrls(), String.class)).permitAll().anyRequest()
				.authenticated())
				.oauth2ResourceServer(
						oauth2 -> oauth2.opaqueToken(token -> token.introspector(customOpaqueTokenIntrospector))
								.authenticationEntryPoint(resourceAuthExceptionEntryPoint)
								.bearerTokenResolver(bearerTokenExtractor))
				.headers().frameOptions().disable().and().csrf().disable();

		return http.build();
	}
}
