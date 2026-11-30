package com.bixww.auth.sys.dto;

import com.bixww.auth.sys.model.SysMenu;
import com.bixww.auth.sys.model.SysRolesMenus;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * @description 属性参数
 * @author water-platform
 * @date 2020-04-23 11:43:53
 */
public class SysRoleDto {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("数据权限")
    private String dataScope;

    @ApiModelProperty("创建日期")
    private Date createDate;

    @ApiModelProperty("modified_date")
    private Date modifiedDate;

    private List<SysMenu> children;

    public SysRoleDto() {
    }

    public SysRoleDto(String id, String name, String description, String dataScope, Date createDate, Date modifiedDate) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.dataScope = dataScope;
        this.createDate = createDate;
        this.modifiedDate = modifiedDate;
    }

    public List<SysMenu> getChildren() {
        return children;
    }

    public void setChildren(List<SysMenu> children) {
        this.children = children;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDataScope() {
        return dataScope;
    }

    public void setDataScope(String dataScope) {
        this.dataScope = dataScope;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Date modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

}
