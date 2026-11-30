package com.bixww.auth.sys.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("ss_sys_roles_stations")
public class SysRolesStations {

    @TableId
    private String roleId;
    private String stcd;

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public SysRolesStations() {
    }

    public SysRolesStations(String roleId, String stcd) {
        this.roleId = roleId;
        this.stcd = stcd;
    }
}
