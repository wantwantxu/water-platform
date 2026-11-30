package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @description 查询参数
 * @author water-platform
 * @date 2020-04-23 11:23:07
 */
public class SysDeptQuery {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("上级部门")
    private String pid;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("创建日期")
    private Date createDate = new Date();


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
