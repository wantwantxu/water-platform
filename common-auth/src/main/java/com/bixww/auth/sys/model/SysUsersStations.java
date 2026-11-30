package com.bixww.auth.sys.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_SYS_USERS_STATIONS")
public class SysUsersStations {

    private String userId;
    private String stcd;
    private String tm;
    private String status;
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
