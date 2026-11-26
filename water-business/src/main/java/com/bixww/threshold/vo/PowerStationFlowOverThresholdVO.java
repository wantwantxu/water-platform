package com.bixww.threshold.vo;

/**
 * 电站流量超限报警阈值。
 */
public class PowerStationFlowOverThresholdVO extends PowerStationConfigBaseVO {

    /** 流量超限阈值（m³/s） */
    private Double flowThreshold;

    public Double getFlowThreshold() {
        return flowThreshold;
    }

    public void setFlowThreshold(Double flowThreshold) {
        this.flowThreshold = flowThreshold;
    }
}
