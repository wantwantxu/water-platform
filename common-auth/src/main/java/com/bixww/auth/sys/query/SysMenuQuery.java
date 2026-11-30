package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

/**
 * @description 查询参数
 * @author water-platform
 * @date 2020-04-23 11:20:46
 */
public class SysMenuQuery {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("菜单名称")
    private String name;

    @ApiModelProperty("上级菜单id")
    private String pid;

    @ApiModelProperty("链接地址")
    private String path;

    @ApiModelProperty("状态")
    private Integer isShow;

    @ApiModelProperty("类型")
    private Integer type;

    @ApiModelProperty("系统id")
    private String sysId;

    @ApiModelProperty("系统名称")
    private String sysName;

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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
