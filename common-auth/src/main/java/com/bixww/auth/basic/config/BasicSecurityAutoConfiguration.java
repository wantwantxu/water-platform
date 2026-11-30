package com.bixww.auth.basic.config;

import com.bixww.auth.basic.component.DynamicAccessDecisionManager;
import com.bixww.auth.basic.component.DynamicSecurityFilter;
import com.bixww.auth.basic.component.DynamicSecurityMetadataSource;
import com.bixww.auth.basic.component.JwtAuthenticationTokenFilter;
import com.bixww.auth.basic.component.RestAuthenticationEntryPoint;
import com.bixww.auth.basic.component.RestfulAccessDeniedHandler;
import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.auth.basic.util.JwtTokenUtil;
import com.bixww.auth.core.component.PermissionService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Basic JWT 安全模式自动配置
 * 当 platform.auth.mode=basic 时激活
 */
@AutoConfiguration
@Import(SecurityConfig.class)
@EnableConfigurationProperties(IgnoreUrlsConfig.class)
@ConditionalOnProperty(name = "platform.auth.mode", havingValue = "basic")
public class BasicSecurityAutoConfiguration {

	/**
	 * 鉴权具体的实现逻辑（与 OAuth2 模式共用 PermissionService）
	 * @return （#pms.xxx）
	 */
	@Bean("pms")
	public PermissionService permissionService() {
		return new PermissionService();
	}

	@Bean
	public JwtTokenUtil jwtTokenUtil() {
		return new JwtTokenUtil();
	}

	@Bean
	public LoginTokenRedisService loginTokenRedisService() {
		return new LoginTokenRedisService();
	}

	@Bean
	public JwtAuthenticationTokenFilter jwtAuthenticationTokenFilter() {
		return new JwtAuthenticationTokenFilter();
	}

	@Bean
	public RestfulAccessDeniedHandler restfulAccessDeniedHandler() {
		return new RestfulAccessDeniedHandler();
	}

	@Bean
	public RestAuthenticationEntryPoint restAuthenticationEntryPoint() {
		return new RestAuthenticationEntryPoint();
	}

	@ConditionalOnBean(name = "dynamicSecurityService")
	@Bean
	public DynamicAccessDecisionManager dynamicAccessDecisionManager() {
		return new DynamicAccessDecisionManager();
	}

	@ConditionalOnBean(name = "dynamicSecurityService")
	@Bean
	public DynamicSecurityFilter dynamicSecurityFilter() {
		return new DynamicSecurityFilter();
	}

	@ConditionalOnBean(name = "dynamicSecurityService")
	@Bean
	public DynamicSecurityMetadataSource dynamicSecurityMetadataSource() {
		return new DynamicSecurityMetadataSource();
	}
}
