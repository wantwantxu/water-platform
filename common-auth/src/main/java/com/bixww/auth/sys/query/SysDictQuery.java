package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author water-platform
 * @description 查询参数
 * @date 2020-04-23 11:54:20
 */
public class SysDictQuery {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("父id")
    private Integer pid;

    @ApiModelProperty("数据类别")
    private String dictType;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("create_date")
    private Date createDate;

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

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }
}
