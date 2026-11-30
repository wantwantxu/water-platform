package com.bixww.auth.sys.query;

import java.io.Serializable;

/**
 * OAuth2 客户端查询参数，主要用于单点登录 ssoLogin 场景接收 clientId 与 code。
 *
 * 注意：类名 {@code OathClientQuery}（非 OAuth）是为了与
 * {@code SysUserController.ssoLogin(OathClientQuery)} 的既有签名保持一致。
 *
 * @author water-platform
 */
public class OathClientQuery implements Serializable {

    private String clientId;

    private String code;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
