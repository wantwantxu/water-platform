package com.bixww.auth.oauth.support.handler;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;

@Slf4j
public class SsoLogoutSuccessHandler implements LogoutSuccessHandler {

	private static final String REDIRECT_URL = "redirect_url";

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
			throws IOException {
		if (response == null) {
			return;
		}

		String redirectUrl = request.getParameter(REDIRECT_URL);
		if (StrUtil.isBlank(redirectUrl)) {
			redirectUrl = localReferer(request);
		}
		if (isLocalRedirect(redirectUrl)) {
			response.sendRedirect(redirectUrl);
		}
	}

	private String localReferer(HttpServletRequest request) {
		String referer = request.getHeader(HttpHeaders.REFERER);
		if (StrUtil.isBlank(referer)) {
			return null;
		}
		try {
			URI uri = URI.create(referer);
			if (!request.getServerName().equalsIgnoreCase(uri.getHost())
					|| request.getServerPort() != effectivePort(uri)) {
				return null;
			}
			StringBuilder path = new StringBuilder(StrUtil.nullToEmpty(uri.getRawPath()));
			if (StrUtil.isNotBlank(uri.getRawQuery())) {
				path.append('?').append(uri.getRawQuery());
			}
			return path.toString();
		}
		catch (IllegalArgumentException ex) {
			log.warn("忽略非法退出回调地址");
			return null;
		}
	}

	private int effectivePort(URI uri) {
		if (uri.getPort() != -1) {
			return uri.getPort();
		}
		return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
	}

	private boolean isLocalRedirect(String targetUrl) {
		return StrUtil.isNotBlank(targetUrl) && targetUrl.startsWith("/") && !targetUrl.startsWith("//")
				&& !targetUrl.contains("\\");
	}

}
