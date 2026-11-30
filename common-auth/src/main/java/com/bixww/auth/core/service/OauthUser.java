package com.bixww.auth.core.service;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.SpringSecurityCoreVersion;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lengleng
 * @date 2019/2/1 扩展用户信息
 */
public class OauthUser extends User implements OAuth2AuthenticatedPrincipal {

	private static final long serialVersionUID = SpringSecurityCoreVersion.SERIAL_VERSION_UID;

	/**
	 * 用户ID
	 */
	@Getter
	@JsonSerialize(using = ToStringSerializer.class)
	private final String id;

	/**
	 * 部门ID
	 */
	@Getter
	@JsonSerialize(using = ToStringSerializer.class)
	private final List<String> deptIds;

	/**
	 * 手机号
	 */
	@Getter
	private final String phone;

	/**
	 * 数据范围（对应 DataScopeEnum code）
	 */
	@Getter
	private final String dataScope;

	public OauthUser(String id, List<String> deptIds, String username, String password, String phone, boolean enabled,
					 boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked,
					 Collection<? extends GrantedAuthority> authorities) {
		this(id, deptIds, username, password, phone, null, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
	}

	public OauthUser(String id, List<String> deptIds, String username, String password, String phone, String dataScope,
					 boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked,
					 Collection<? extends GrantedAuthority> authorities) {
		super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
		this.id = id;
		this.deptIds = deptIds;
		this.phone = phone;
		this.dataScope = dataScope;
	}

	/**
	 * Get the OAuth 2.0 token attributes
	 * @return the OAuth 2.0 token attributes
	 */
	@Override
	public Map<String, Object> getAttributes() {
		return new HashMap<>();
	}

	@Override
	public String getName() {
		return this.getUsername();
	}

}
