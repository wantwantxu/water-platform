package com.bixww.threshold.vo;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class BasinThresholdVO {
    @NotBlank(message = "流域编码必填")
    private String stcd;
    @NotBlank(message = "流域名称必填")
    private String stnm;
    @DecimalMin(value = "0", message = "阈值不能为负数")
    private Double threeHourThreshold;
    private Double sixHourThreshold;
    private Double twelveHourThreshold;

    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;
    private String basinId;
    private Integer stationCount;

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

    public Double getTwelveHourThreshold() {
        return twelveHourThreshold;
    }

    public void setTwelveHourThreshold(Double twelveHourThreshold) {
        this.twelveHourThreshold = twelveHourThreshold;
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

    public String getBasinId() {
        return basinId;
    }

    public void setBasinId(String basinId) {
        this.basinId = basinId;
    }

    public Integer getStationCount() {
        return stationCount;
    }

    public void setStationCount(Integer stationCount) {
        this.stationCount = stationCount;
    }
}
