package com.bixww.ss.dto;

public class SsGridsetDto {
    private String basinCode;
    private String basinName;
    private Double avgData;
    private Integer range;
    private String tm;

    public String getBasinCode() {
        return basinCode;
    }

    public void setBasinCode(String basinCode) {
        this.basinCode = basinCode;
    }

    public String getBasinName() {
        return basinName;
    }

    public void setBasinName(String basinName) {
        this.basinName = basinName;
    }

    public Double getAvgData() {
        return avgData;
    }

    public void setAvgData(Double avgData) {
        this.avgData = avgData;
    }

    public Integer getRange() {
        return range;
    }

    public void setRange(Integer range) {
        this.range = range;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }
}
