package com.bixww.auth.core.util;

import com.bixww.auth.core.service.OauthUser;
import com.bixww.common.constants.Constants;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 安全工具类
 * 兼容 OAuth2 模式（OauthUser principal）和 Basic JWT 模式（UserDetails principal）
 */
@UtilityClass
public class SecurityUtils {

	/**
	 * 获取Authentication
	 */
	public Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	/**
	 * 获取用户
	 * OAuth2 模式：principal 为 OauthUser，直接返回
	 * Basic JWT 模式：principal 为 UserDetails，包装为 OauthUser 返回
	 */
	public OauthUser getUser(Authentication authentication) {
		Object principal = authentication.getPrincipal();
		if (principal instanceof OauthUser) {
			return (OauthUser) principal;
		}
		// Basic JWT 模式：将 UserDetails 包装为 OauthUser
		if (principal instanceof UserDetails) {
			return wrapUserDetails((UserDetails) principal);
		}
		return null;
	}

	/**
	 * 获取用户
	 */
	public OauthUser getUser() {
		Authentication authentication = getAuthentication();
		if (authentication == null) {
			return null;
		}
		return getUser(authentication);
	}

	/**
	 * 获取用户角色信息
	 * @return 角色集合
	 */
	public List<Long> getRoles() {
		Authentication authentication = getAuthentication();
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

		List<Long> roleIds = new ArrayList<>();
		authorities.stream()
				.filter(granted -> granted.getAuthority() != null && granted.getAuthority().startsWith(Constants.ROLE))
				.forEach(granted -> roleIds.add(Long.parseLong(granted.getAuthority().substring(Constants.ROLE.length()))));
		return roleIds;
	}

	/**
	 * 将 UserDetails 包装为 OauthUser
	 * Basic JWT 模式下，id/deptIds/phone 等扩展字段不可用，使用默认值
	 * 供 JwtAuthenticationTokenFilter 和内部使用
	 */
	public OauthUser wrapUserDetails(UserDetails userDetails) {
		if (userDetails instanceof OauthUser) {
			return (OauthUser) userDetails;
		}
		return new OauthUser(
				"0",
				Collections.emptyList(),
				userDetails.getUsername(),
				userDetails.getPassword(),
				null,
				userDetails.isEnabled(),
				userDetails.isAccountNonExpired(),
				userDetails.isCredentialsNonExpired(),
				userDetails.isAccountNonLocked(),
				userDetails.getAuthorities()
		);
	}

}
