package com.bixww.threshold.vo;

/**
 * 电站流量涨幅报警阈值。
 */
public class PowerStationFlowUpThresholdVO extends PowerStationConfigBaseVO {

    /** 流量涨幅阈值（m³/s） */
    private Double flowUpThreshold;

    public Double getFlowUpThreshold() {
        return flowUpThreshold;
    }

    public void setFlowUpThreshold(Double flowUpThreshold) {
        this.flowUpThreshold = flowUpThreshold;
    }
}
