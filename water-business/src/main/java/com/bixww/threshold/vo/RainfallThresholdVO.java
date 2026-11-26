package com.bixww.threshold.vo;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class RainfallThresholdVO {
    @NotBlank(message = "站点编码必填")
    private String stcd; // 直接使用前端字段名

    @NotBlank(message = "站点名称必填")
    private String stnm;

    @DecimalMin(value = "0", message = "阈值不能为负数")
    private Double oneHourThreshold; // 1小时雨量阈值

    private Double threeHourThreshold; // 3小时雨量阈值（允许为空）
    private Double sixHourThreshold; // 6小时雨量阈值（允许为空）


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

    public Double getOneHourThreshold() {
        return oneHourThreshold;
    }

    public void setOneHourThreshold(Double oneHourThreshold) {
        this.oneHourThreshold = oneHourThreshold;
    }

    public Double getThreeHourThreshold() {
        return threeHourThreshold;
    }

    public void setThreeHourThreshold(Double threeHourThreshold) {
        this.threeHourThreshold = threeHourThreshold;
    }

    public Double getSixHourThreshold() {
        return sixHourThreshold;
    }

    public void setSixHourThreshold(Double sixHourThreshold) {
        this.sixHourThreshold = sixHourThreshold;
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