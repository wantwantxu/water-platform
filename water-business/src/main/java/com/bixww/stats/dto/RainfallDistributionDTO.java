package com.bixww.stats.dto;

public class RainfallDistributionDTO {
    private String range;         // 强度区间
    private Integer stationCount; // 站点数量
    private Double percentage;    // 百分比

    public String getPercentageText() {
        return String.format("%.2f%%", percentage);
    }

    public RainfallDistributionDTO() {

    }

    public RainfallDistributionDTO(String range, Integer stationCount, Double percentage) {
        this.range = range;
        this.stationCount = stationCount;
        this.percentage = percentage;
    }

    public String getRange() {
        return range;
    }

    public void setRange(String range) {
        this.range = range;
    }

    public Integer getStationCount() {
        return stationCount;
    }

    public void setStationCount(Integer stationCount) {
        this.stationCount = stationCount;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}