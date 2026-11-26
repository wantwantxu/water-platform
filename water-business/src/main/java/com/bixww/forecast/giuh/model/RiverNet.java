package com.bixww.forecast.giuh.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("ss_fcst_river_net")
public class RiverNet {
    private String objectsId;
    private Integer riverNetLevel;
    private Integer riverNum;
    private Float totalLength;
    private Float avgLength;
    private Float totalCatchmentArea;
    private Float avgCatchmentArea;
    private Float riverNumRate;
    private Float riverLengthRate;
    private Float areaRate;

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public Integer getRiverNetLevel() {
        return riverNetLevel;
    }

    public void setRiverNetLevel(Integer riverNetLevel) {
        this.riverNetLevel = riverNetLevel;
    }

    public Integer getRiverNum() {
        return riverNum;
    }

    public void setRiverNum(Integer riverNum) {
        this.riverNum = riverNum;
    }

    public Float getTotalLength() {
        return totalLength;
    }

    public void setTotalLength(Float totalLength) {
        this.totalLength = totalLength;
    }

    public Float getAvgLength() {
        return avgLength;
    }

    public void setAvgLength(Float avgLength) {
        this.avgLength = avgLength;
    }

    public Float getTotalCatchmentArea() {
        return totalCatchmentArea;
    }

    public void setTotalCatchmentArea(Float totalCatchmentArea) {
        this.totalCatchmentArea = totalCatchmentArea;
    }

    public Float getAvgCatchmentArea() {
        return avgCatchmentArea;
    }

    public void setAvgCatchmentArea(Float avgCatchmentArea) {
        this.avgCatchmentArea = avgCatchmentArea;
    }

    public Float getRiverNumRate() {
        return riverNumRate;
    }

    public void setRiverNumRate(Float riverNumRate) {
        this.riverNumRate = riverNumRate;
    }

    public Float getRiverLengthRate() {
        return riverLengthRate;
    }

    public void setRiverLengthRate(Float riverLengthRate) {
        this.riverLengthRate = riverLengthRate;
    }

    public Float getAreaRate() {
        return areaRate;
    }

    public void setAreaRate(Float areaRate) {
        this.areaRate = areaRate;
    }
}
