package com.bixww.stats.vo;

import java.math.BigDecimal;

public class DayavRiverVO {
    private int day;               // 日期（1-31）
    private BigDecimal avgZ;       // 日平均水位
    private BigDecimal maxZ;       // 日最高水位
    private BigDecimal minZ;       // 日最低水位

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public BigDecimal getAvgZ() {
        return avgZ;
    }

    public void setAvgZ(BigDecimal avgZ) {
        this.avgZ = avgZ;
    }

    public BigDecimal getMaxZ() {
        return maxZ;
    }

    public void setMaxZ(BigDecimal maxZ) {
        this.maxZ = maxZ;
    }

    public BigDecimal getMinZ() {
        return minZ;
    }

    public void setMinZ(BigDecimal minZ) {
        this.minZ = minZ;
    }
}