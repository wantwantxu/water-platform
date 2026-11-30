package com.bixww.auth.sys.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("ss_sys_roles_base_layers")
public class SysRolesBaseLayers {
    /**
     * 主键ID
     */
    private String id;

    /**
     * 角色ID
     */
    private String roleId;

    /**
     * 底图ID
     */
    private Long baseLayerId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public Long getBaseLayerId() {
        return baseLayerId;
    }

    public void setBaseLayerId(Long baseLayerId) {
        this.baseLayerId = baseLayerId;
    }
}
