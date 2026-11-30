package com.bixww.auth.sys.dto;

import io.swagger.annotations.ApiModelProperty;

public class SysUsersStationsDto {

    @ApiModelProperty(name = "用户名")
    private String userId;
    @ApiModelProperty(name = "测站编码")
    private String stcd;
    @ApiModelProperty(name = "测站名称")
    private String stnm;
    @ApiModelProperty(name = "测站类型")
    private String sttp;
    @ApiModelProperty(name = "状态")
    private String status;
    @ApiModelProperty(name = "id")
    private String id;

    public SysUsersStationsDto(String userId, String stcd, String stnm, String sttp, String status, String id) {
        this.userId = userId;
        this.stcd = stcd;
        this.stnm = stnm;
        this.sttp = sttp;
        this.status = status;
        this.id = id;
    }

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

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getSttp() {
        return sttp;
    }

    public void setSttp(String sttp) {
        this.sttp = sttp;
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
