package com.bixww.auth.sys.dto;

import com.bixww.xcommon.annotation.TreeElement;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description 属性参数
 * @author water-platform
 * @date 2020-04-23 11:20:46
 */
public class SysMenuDto {

    @TreeElement(name="id")
    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("菜单名称")
    private String name;

    @TreeElement(name="pid")
    @ApiModelProperty("上级菜单id")
    private String pid;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("图标")
    private String icon;

    @ApiModelProperty("链接地址")
    private String path;

    @ApiModelProperty("是否显示")
    private Integer isShow;

    @ApiModelProperty("权限标识")
    private String permission;

    @ApiModelProperty("类型")
    private Integer type;

    @ApiModelProperty("组件")
    private String viewPath;

    @ApiModelProperty("系统id")
    private String sysId;

    @ApiModelProperty("系统名称")
    private String sysName;

    @TreeElement(name="children")
    private List<SysMenuDto> children = new ArrayList<>();


    public SysMenuDto() {
    }


    public SysMenuDto(String id, String name, String pid, Integer sort, String icon, String path, Integer isShow, String permission, Integer type, String viewPath) {
        this.id = id;
        this.name = name;
        this.pid = pid;
        this.sort = sort;
        this.icon = icon;
        this.path = path;
        this.isShow = isShow;
        this.permission = permission;
        this.type = type;
        this.viewPath = viewPath;
    }

    public SysMenuDto(String id, String name, String pid, Integer sort, String icon, String path, Integer isShow, String permission, Integer type, String viewPath, String sysId, List<SysMenuDto> children) {
        this.id = id;
        this.name = name;
        this.pid = pid;
        this.sort = sort;
        this.icon = icon;
        this.path = path;
        this.isShow = isShow;
        this.permission = permission;
        this.type = type;
        this.viewPath = viewPath;
        this.sysId = sysId;
        this.children = children;
    }

    public String getSysName() {
        return sysName;
    }

    public void setSysName(String sysName) {
        this.sysName = sysName;
    }

    public String getSysId() {
        return sysId;
    }

    public void setSysId(String sysId) {
        this.sysId = sysId;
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

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer getIsShow() {
        return isShow;
    }

    public void setIsShow(Integer isShow) {
        this.isShow = isShow;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getViewPath() {
        return viewPath;
    }

    public void setViewPath(String viewPath) {
        this.viewPath = viewPath;
    }

    public List<SysMenuDto> getChildren() {
        return children;
    }

    public void setChildren(List<SysMenuDto> children) {
        this.children = children;
    }
}
