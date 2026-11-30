package com.bixww.auth.sys.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_SYS_ROLES_CLIENTS")
public class SysRolesClients {

    private String roleId;

    private String clientId;

    public SysRolesClients() {
    }

    public SysRolesClients(String roleId, String clientId) {
        this.roleId = roleId;
        this.clientId = clientId;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}
