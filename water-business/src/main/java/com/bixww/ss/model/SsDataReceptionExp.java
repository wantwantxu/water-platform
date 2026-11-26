package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;


@TableName("SS_DATARECEPTION_EXP")
public class SsDataReceptionExp {

    private String id;

    private String stcd;

    private String stnm;

    private String type;

    private Date tm;

    private String comments;

    public SsDataReceptionExp() {

    }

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
