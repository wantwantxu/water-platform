package com.bixww.auth.sys.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @description 属性参数
 * @author water-platform
 * @date 2020-04-23 11:43:53
 */
public class SysRolesMenusDto {

    @ApiModelProperty("角色ID")
    private String roleId;

    @ApiModelProperty("菜单ID")
    private String menuId;

    @ApiModelProperty("菜单IDs")
    private String[] menuIds;

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getMenuId() {
        return menuId;
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }

    public String[] getMenuIds() {
        return menuIds;
    }

    public void setMenuIds(String[] menuIds) {
        this.menuIds = menuIds;
    }
}
