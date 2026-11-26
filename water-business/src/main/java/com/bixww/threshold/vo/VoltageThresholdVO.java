package com.bixww.threshold.vo;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class VoltageThresholdVO {
    @NotBlank(message = "站点编码必填")
    private String stcd; // 直接使用前端字段?

    @NotBlank(message = "站点名称必填")
    private String stnm;

    @DecimalMin(value = "0", message = "阈不能为负数")
    private Double voltageThreshold; // 1小时雨量阈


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

    public Double getVoltageThreshold() {
        return voltageThreshold;
    }

    public void setVoltageThreshold(Double voltageThreshold) {
        this.voltageThreshold = voltageThreshold;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}