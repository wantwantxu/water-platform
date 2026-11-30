package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

/**
 * 系统查询参数
 */
public class SysSystemQuery {

    @ApiModelProperty("系统ID")
    private String id;

    @ApiModelProperty("系统名称")
    private String name;

    @ApiModelProperty("系统编码")
    private String code;

    @ApiModelProperty("状态: 0-禁用 1-启用")
    private Integer status;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
