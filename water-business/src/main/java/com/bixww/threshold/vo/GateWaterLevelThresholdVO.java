package com.bixww.threshold.vo;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class GateWaterLevelThresholdVO {
    @NotBlank(message = "站点编码必填")
    private String stcd;

    @NotBlank(message = "站点名称必填")
    private String stnm;

    /**
     * 站点类型：gate=闸门（闸前/闸后），canal=渠道旁水位站（单水位）
     */
    private String stationType;

    @DecimalMin(value = "0", message = "闸前水位不能为负数")
    private Double gateWaterLevelFrontThreshold;

    @DecimalMin(value = "0", message = "闸后水位不能为负数")
    private Double gateWaterLevelBackThreshold;

    /** 渠道水位站阈值（超水位报警） */
    @DecimalMin(value = "0", message = "水位阈值不能为负数")
    private Double waterLevelThreshold;

    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;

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

    public String getStationType() {
        return stationType;
    }

    public void setStationType(String stationType) {
        this.stationType = stationType;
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

    public Double getGateWaterLevelFrontThreshold() {
        return gateWaterLevelFrontThreshold;
    }

    public void setGateWaterLevelFrontThreshold(Double gateWaterLevelFrontThreshold) {
        this.gateWaterLevelFrontThreshold = gateWaterLevelFrontThreshold;
    }

    public Double getGateWaterLevelBackThreshold() {
        return gateWaterLevelBackThreshold;
    }

    public void setGateWaterLevelBackThreshold(Double gateWaterLevelBackThreshold) {
        this.gateWaterLevelBackThreshold = gateWaterLevelBackThreshold;
    }

    public Double getWaterLevelThreshold() {
        return waterLevelThreshold;
    }

    public void setWaterLevelThreshold(Double waterLevelThreshold) {
        this.waterLevelThreshold = waterLevelThreshold;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
