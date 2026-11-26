package com.bixww.duty.query;

public class ConfigWarnQuery {
    private String stcd;
    private String stnm;
    private String warnType;
    private Integer duration;

    public ConfigWarnQuery() {
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public ConfigWarnQuery(String warnType) {
        this.warnType = warnType;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getWarnType() {
        return warnType;
    }

    public void setWarnType(String warnType) {
        this.warnType = warnType;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }
}
