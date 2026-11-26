package com.bixww.auth.oauth.support.core;

import com.bixww.auth.oauth.support.handler.FormAuthenticationFailureHandler;
import com.bixww.auth.oauth.support.handler.FormAuthenticationSuccessHandler;
import com.bixww.auth.oauth.support.handler.SsoLogoutSuccessHandler;
import org.springframework.context.ApplicationContext;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

/**
 * 基于授权码模式 统一认证登录 spring security & sas 都可以使用 所以抽取成 HttpConfigurer
 */
public final class FormIdentityLoginConfigurer
		extends AbstractHttpConfigurer<FormIdentityLoginConfigurer, HttpSecurity> {

	@Override
	public void init(HttpSecurity http) throws Exception {
		// 从Spring容器中获取需要的Bean
		FormAuthenticationFailureHandler failureHandler =
				http.getSharedObject(ApplicationContext.class)
						.getBean(FormAuthenticationFailureHandler.class);
		FormAuthenticationSuccessHandler successHandler =
				http.getSharedObject(ApplicationContext.class)
						.getBean(FormAuthenticationSuccessHandler.class);

		http.formLogin(formLogin -> {
			formLogin.loginPage("/token/login");
			formLogin.loginProcessingUrl("/token/form");
			formLogin.successHandler(successHandler);
			formLogin.failureHandler(failureHandler);

		}).logout(logout -> logout.logoutUrl("/oauth2/logout")
						.logoutSuccessHandler(new SsoLogoutSuccessHandler())
						.deleteCookies("JSESSIONID")
						.invalidateHttpSession(true)) // SSO登出成功处理
				.csrf(AbstractHttpConfigurer::disable);
	}

}
