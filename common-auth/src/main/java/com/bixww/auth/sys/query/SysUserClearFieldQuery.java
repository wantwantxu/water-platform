package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

public class SysUserClearFieldQuery {

    @ApiModelProperty("用户id")
    private String id;

    @ApiModelProperty("需要清空的字段名")
    private String field;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }
}
