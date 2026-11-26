package com.bixww.threshold.vo;

/**
 * 电站流量降幅报警阈值。
 */
public class PowerStationFlowDownThresholdVO extends PowerStationConfigBaseVO {

    /** 流量降幅阈值（m³/s） */
    private Double flowDownThreshold;

    public Double getFlowDownThreshold() {
        return flowDownThreshold;
    }

    public void setFlowDownThreshold(Double flowDownThreshold) {
        this.flowDownThreshold = flowDownThreshold;
    }
}
