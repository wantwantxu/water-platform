package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

public class SysUsersStationsQuery {

    @ApiModelProperty("用户名id")
    private String userId;
    @ApiModelProperty("测站编码")
    private String stcd;
    @ApiModelProperty("时间")
    private String tm;
    @ApiModelProperty("状态：1.启用,2.禁用")
    private String status;
    @ApiModelProperty("id")
    private String id;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
