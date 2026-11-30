package com.bixww.auth.sys.dto;

import io.swagger.annotations.ApiModelProperty;

public class SysRolesClientsDto {

//    @ApiModelProperty(name = "角色id")
    private String roleId;
//    @ApiModelProperty(name = "应用id")
    private String clientId;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
