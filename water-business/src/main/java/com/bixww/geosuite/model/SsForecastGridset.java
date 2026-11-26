package com.bixww.geosuite.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("Eis_SNDT_RainForecast")
public class SsForecastGridset {
    private String tm;
    private Double lon;
    private Double lat;
    private Double data;
    private Integer period;

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getData() {
        return data;
    }

    public void setData(Double data) {
        this.data = data;
    }

    public Integer getPeriod() {
        return period;
    }

    public void setPeriod(Integer period) {
        this.period = period;
    }
}
