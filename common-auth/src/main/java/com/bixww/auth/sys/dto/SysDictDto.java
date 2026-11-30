package com.bixww.auth.sys.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @description 属性参数
 * @author water-platform
 * @date 2020-04-23 11:54:20
 */
public class SysDictDto {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("父id")
    private Integer pid;

    @ApiModelProperty("数据类别")
    private String dictType;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("值")
    private String value;

    @ApiModelProperty("顺序")
    private Integer sort;

    @ApiModelProperty("数据描述")
    private String description;

    @ApiModelProperty("create_date")
    private Date createDate;

    @ApiModelProperty("modified_date")
    private Date modifiedDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getPid() {
        return pid;
    }

    public void setPid(Integer pid) {
        this.pid = pid;
    }

    public String getDictType() {
        return dictType;
    }

    public void setDictType(String dictType) {
        this.dictType = dictType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
