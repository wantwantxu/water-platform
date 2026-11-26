package com.bixww.threshold.dto;

import java.math.BigDecimal;

public class ConfigWarnDTO {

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


    private Integer status;

    private Integer notifyRuleId;
    private String notifyRuleName;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getNotifyRuleId() {
        return notifyRuleId;
    }

    public void setNotifyRuleId(Integer notifyRuleId) {
        this.notifyRuleId = notifyRuleId;
    }

    public String getNotifyRuleName() {
        return notifyRuleName;
    }

    public void setNotifyRuleName(String notifyRuleName) {
        this.notifyRuleName = notifyRuleName;
    }
}
