package com.bixww.duty.dto;

import java.math.BigDecimal;

public class RainfallThresholdDTO {
    private Integer id;
    private String warnName;
    private String warnType;
    private String stcd;
    private String stnm;
    private String addvcd;
    private Integer duration;
    private Integer level;
    private BigDecimal thresholdMin;
    private BigDecimal thresholdMax;

    private String staffTagName;
    private String staffTagId;
    private String notifyMethod;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getWarnName() {
        return warnName;
    }

    public void setWarnName(String warnName) {
        this.warnName = warnName;
    }

    public String getWarnType() {
        return warnType;
    }

    public void setWarnType(String warnType) {
        this.warnType = warnType;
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

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public BigDecimal getThresholdMin() {
        return thresholdMin;
    }

    public void setThresholdMin(BigDecimal thresholdMin) {
        this.thresholdMin = thresholdMin;
    }

    public BigDecimal getThresholdMax() {
        return thresholdMax;
    }

    public void setThresholdMax(BigDecimal thresholdMax) {
        this.thresholdMax = thresholdMax;
    }

    public String getStaffTagName() {
        return staffTagName;
    }

    public void setStaffTagName(String staffTagName) {
        this.staffTagName = staffTagName;
    }

    public String getStaffTagId() {
        return staffTagId;
    }

    public void setStaffTagId(String staffTagId) {
        this.staffTagId = staffTagId;
    }

    public String getNotifyMethod() {
        return notifyMethod;
    }

    public void setNotifyMethod(String notifyMethod) {
        this.notifyMethod = notifyMethod;
    }
}
