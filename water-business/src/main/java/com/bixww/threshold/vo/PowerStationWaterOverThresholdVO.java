package com.bixww.threshold.vo;

/**
 * 电站水位超限报警阈值。
 */
public class PowerStationWaterOverThresholdVO extends PowerStationConfigBaseVO {

    /** 水位超限报警阈值（m） */
    private Double waterLevelThreshold;

    /**
     * 正常蓄水位（m），仅记录，不参与报警判定。
     * 持久化在 powerStation_water_over 的 thresholdMax。
     */
    private Double normalStorageLevel;

    public Double getWaterLevelThreshold() {
        return waterLevelThreshold;
    }

    public void setWaterLevelThreshold(Double waterLevelThreshold) {
        this.waterLevelThreshold = waterLevelThreshold;
    }

    public Double getNormalStorageLevel() {
        return normalStorageLevel;
    }

    public void setNormalStorageLevel(Double normalStorageLevel) {
        this.normalStorageLevel = normalStorageLevel;
    }
}
