package com.bixww.auth.oauth.config;

import com.bixww.auth.oauth.component.SecurityInnerAspect;
import com.bixww.auth.oauth.service.RedisOAuth2AuthorizationService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * OAuth2 模式自动配置
 * 当 platform.auth.mode=oauth2 或未配置时激活
 * 注册 OAuth2 专有的 UserDetailsService 和 AuthorizationService
 */
@AutoConfiguration
@ConditionalOnProperty(name = "platform.auth.mode", havingValue = "oauth2", matchIfMissing = true)
public class OAuth2SecurityAutoConfiguration {

	@Bean
	public RedisOAuth2AuthorizationService redisOAuth2AuthorizationService(RedisConnectionFactory connectionFactory) {
		return new RedisOAuth2AuthorizationService(connectionFactory);
	}

	/**
	 * 服务间接口不鉴权处理切面（仅 OAuth2 微服务模式需要）
	 */
	@Bean
	public SecurityInnerAspect securityInnerAspect(HttpServletRequest request) {
		return new SecurityInnerAspect(request);
	}
}
