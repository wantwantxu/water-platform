package com.bixww.threshold.vo;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class ColorThresholdVO {
    @NotBlank(message = "站点编码必填")
    private String stcd; // 直接使用前端字段名
    @NotBlank(message = "站点名称必填")
    private String stnm;
    @DecimalMin(value = "0", message = "阈值不能为负数")
    private Double waterRedThreshold; // 水位红色阈值
    private Double waterOrangeThreshold; // 水位橙色阈值
    private Double waterYellowThreshold; // 水位黄色阈值
    private Double waterBlueThreshold; // 水位蓝色阈值
    private Double flowrateRedThreshold; // 流量红色阈值
    private Double flowrateOrangeThreshold; // 流量橙色阈值
    private Double flowrateYellowThreshold; // 流量黄色阈值
    private Double flowrateBlueThreshold; // 流量蓝色阈值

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

    public Double getWaterRedThreshold() {
        return waterRedThreshold;
    }

    public void setWaterRedThreshold(Double waterRedThreshold) {
        this.waterRedThreshold = waterRedThreshold;
    }

    public Double getWaterOrangeThreshold() {
        return waterOrangeThreshold;
    }

    public void setWaterOrangeThreshold(Double waterOrangeThreshold) {
        this.waterOrangeThreshold = waterOrangeThreshold;
    }

    public Double getWaterYellowThreshold() {
        return waterYellowThreshold;
    }

    public void setWaterYellowThreshold(Double waterYellowThreshold) {
        this.waterYellowThreshold = waterYellowThreshold;
    }

    public Double getWaterBlueThreshold() {
        return waterBlueThreshold;
    }

    public void setWaterBlueThreshold(Double waterBlueThreshold) {
        this.waterBlueThreshold = waterBlueThreshold;
    }

    public Double getFlowrateRedThreshold() {
        return flowrateRedThreshold;
    }

    public void setFlowrateRedThreshold(Double flowrateRedThreshold) {
        this.flowrateRedThreshold = flowrateRedThreshold;
    }

    public Double getFlowrateOrangeThreshold() {
        return flowrateOrangeThreshold;
    }

    public void setFlowrateOrangeThreshold(Double flowrateOrangeThreshold) {
        this.flowrateOrangeThreshold = flowrateOrangeThreshold;
    }

    public Double getFlowrateYellowThreshold() {
        return flowrateYellowThreshold;
    }

    public void setFlowrateYellowThreshold(Double flowrateYellowThreshold) {
        this.flowrateYellowThreshold = flowrateYellowThreshold;
    }

    public Double getFlowrateBlueThreshold() {
        return flowrateBlueThreshold;
    }

    public void setFlowrateBlueThreshold(Double flowrateBlueThreshold) {
        this.flowrateBlueThreshold = flowrateBlueThreshold;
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