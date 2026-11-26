package com.bixww.threshold.vo;

import javax.validation.constraints.NotBlank;

/**
 * 闸站工况阈值：电压 / 电流 / 开度。
 * 每个指标可独立选择比较符：gt(＞) / lt(＜) / between(区间外)。
 */
public class GateStationConditionThresholdVO {
    @NotBlank(message = "站点编码必填")
    private String stcd;

    @NotBlank(message = "站点名称必填")
    private String stnm;

    /** gt / lt / between */
    private String voltageOperator;
    private Double voltageThreshold;
    private Double voltageThresholdMin;
    private Double voltageThresholdMax;

    private String currentOperator;
    private Double currentThreshold;
    private Double currentThresholdMin;
    private Double currentThresholdMax;

    private String gateOpenOperator;
    private Double gateOpenThreshold;
    private Double gateOpenThresholdMin;
    private Double gateOpenThresholdMax;

    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;

    public String getStcd() { return stcd; }
    public void setStcd(String stcd) { this.stcd = stcd; }
    public String getStnm() { return stnm; }
    public void setStnm(String stnm) { this.stnm = stnm; }

    public String getVoltageOperator() { return voltageOperator; }
    public void setVoltageOperator(String voltageOperator) { this.voltageOperator = voltageOperator; }
    public Double getVoltageThreshold() { return voltageThreshold; }
    public void setVoltageThreshold(Double voltageThreshold) { this.voltageThreshold = voltageThreshold; }
    public Double getVoltageThresholdMin() { return voltageThresholdMin; }
    public void setVoltageThresholdMin(Double voltageThresholdMin) { this.voltageThresholdMin = voltageThresholdMin; }
    public Double getVoltageThresholdMax() { return voltageThresholdMax; }
    public void setVoltageThresholdMax(Double voltageThresholdMax) { this.voltageThresholdMax = voltageThresholdMax; }

    public String getCurrentOperator() { return currentOperator; }
    public void setCurrentOperator(String currentOperator) { this.currentOperator = currentOperator; }
    public Double getCurrentThreshold() { return currentThreshold; }
    public void setCurrentThreshold(Double currentThreshold) { this.currentThreshold = currentThreshold; }
    public Double getCurrentThresholdMin() { return currentThresholdMin; }
    public void setCurrentThresholdMin(Double currentThresholdMin) { this.currentThresholdMin = currentThresholdMin; }
    public Double getCurrentThresholdMax() { return currentThresholdMax; }
    public void setCurrentThresholdMax(Double currentThresholdMax) { this.currentThresholdMax = currentThresholdMax; }

    public String getGateOpenOperator() { return gateOpenOperator; }
    public void setGateOpenOperator(String gateOpenOperator) { this.gateOpenOperator = gateOpenOperator; }
    public Double getGateOpenThreshold() { return gateOpenThreshold; }
    public void setGateOpenThreshold(Double gateOpenThreshold) { this.gateOpenThreshold = gateOpenThreshold; }
    public Double getGateOpenThresholdMin() { return gateOpenThresholdMin; }
    public void setGateOpenThresholdMin(Double gateOpenThresholdMin) { this.gateOpenThresholdMin = gateOpenThresholdMin; }
    public Double getGateOpenThresholdMax() { return gateOpenThresholdMax; }
    public void setGateOpenThresholdMax(Double gateOpenThresholdMax) { this.gateOpenThresholdMax = gateOpenThresholdMax; }

    public Integer getNotifyRuleId() { return notifyRuleId; }
    public void setNotifyRuleId(Integer notifyRuleId) { this.notifyRuleId = notifyRuleId; }
    public String getNotifyRuleName() { return notifyRuleName; }
    public void setNotifyRuleName(String notifyRuleName) { this.notifyRuleName = notifyRuleName; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
