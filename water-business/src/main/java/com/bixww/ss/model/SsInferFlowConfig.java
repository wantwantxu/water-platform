package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_INFERFLOW_CONFIG")
public class SsInferFlowConfig {

    private String id;

    private String stcd;

    private String stnm;

    private String pid;

    private String type;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
