package com.bixww.auth.sys.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * 系统DTO
 */
public class SysSystemDto {

    @ApiModelProperty("系统ID")
    private String id;

    @ApiModelProperty("系统名称")
    private String name;

    @ApiModelProperty("系统编码")
    private String code;

    @ApiModelProperty("系统图标")
    private String icon;

    @ApiModelProperty("系统描述")
    private String description;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态: 0-禁用 1-启用")
    private Integer status;

    @ApiModelProperty("创建时间")
    private Date createDate;

    public SysSystemDto() {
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }
}
