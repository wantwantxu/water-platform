package com.bixww.auth.oauth.config;

import com.bixww.auth.oauth.endpoint.TokenEndpoint;
import com.bixww.auth.oauth.support.handler.FormAuthenticationFailureHandler;
import com.bixww.auth.oauth.support.handler.FormAuthenticationSuccessHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@ConditionalOnExpression("${platform.auth.authorization-server.enabled:false} and '${platform.auth.mode:oauth2}' == 'oauth2'")
@Import({AuthorizationServerConfiguration.class, TokenEndpoint.class,
        FormAuthenticationSuccessHandler.class, FormAuthenticationFailureHandler.class})
public class OAuth2AuthorizationServerAutoConfiguration {
}
