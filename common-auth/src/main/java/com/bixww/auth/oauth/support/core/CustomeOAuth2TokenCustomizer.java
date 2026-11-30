package com.bixww.auth.oauth.support.core;

import com.bixww.auth.oauth.config.Constants;
import com.bixww.auth.core.service.OauthUser;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenClaimsContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenClaimsSet;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * token 输出增强
 */
public class CustomeOAuth2TokenCustomizer implements OAuth2TokenCustomizer<OAuth2TokenClaimsContext> {

	/**
	 * Customize the OAuth 2.0 Token attributes.
	 * @param context the context containing the OAuth 2.0 Token attributes
	 */
	@Override
	public void customize(OAuth2TokenClaimsContext context) {
		OAuth2TokenClaimsSet.Builder claims = context.getClaims();
		//claims.claim(Constants.DETAILS_LICENSE, Constants.PROJECT_LICENSE);
		String clientId = context.getAuthorizationGrant().getName();
		claims.claim(Constants.CLIENT_ID, clientId);
		// 客户端模式不返回具体用户信息
		if (Constants.CLIENT_CREDENTIALS.equals(context.getAuthorizationGrantType().getValue())) {
			return;
		}

		OauthUser oauthUser = (OauthUser) context.getPrincipal().getPrincipal();
		Map<String, Object> userDetails = new LinkedHashMap<>();
		userDetails.put("id", oauthUser.getId());
		userDetails.put("deptIds", oauthUser.getDeptIds());
		userDetails.put("username", oauthUser.getUsername());
		userDetails.put("phone", oauthUser.getPhone());
		userDetails.put("dataScope", oauthUser.getDataScope());
		claims.claim(Constants.DETAILS_USER, userDetails);
	}

}
