package com.bixww.geosuite.query;

import java.util.List;

public class SsForecastGridsetQuery {

    private String tm;
    private Float lon;
    private Float lat;
    private Double data;
    private Integer period;

    private List<String> timeList; // 新增字段：时间列表

    private Integer periodMin;
    private Integer periodMax;
    private String startDate;
    private String endDate;
    private Float minLon;
    private Float maxLon;
    private Float minLat;
    private Float maxLat;


    public List<String> getTimeList() {
        return timeList;
    }

    public void setTimeList(List<String> timeList) {
        this.timeList = timeList;
    }
    public Integer getPeriodMin() {
        return periodMin;
    }

    public void setPeriodMin(Integer periodMin) {
        this.periodMin = periodMin;
    }

    public Integer getPeriodMax() {
        return periodMax;
    }

    public void setPeriodMax(Integer periodMax) {
        this.periodMax = periodMax;
    }
    public Float getMinLon() {
        return minLon;
    }

    public void setMinLon(Float minLon) {
        this.minLon = minLon;
    }

    public Float getMaxLon() {
        return maxLon;
    }

    public void setMaxLon(Float maxLon) {
        this.maxLon = maxLon;
    }

    public Float getMinLat() {
        return minLat;
    }

    public void setMinLat(Float minLat) {
        this.minLat = minLat;
    }

    public Float getMaxLat() {
        return maxLat;
    }

    public void setMaxLat(Float maxLat) {
        this.maxLat = maxLat;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public Float getLon() {
        return lon;
    }

    public void setLon(Float lon) {
        this.lon = lon;
    }

    public Float getLat() {
        return lat;
    }

    public void setLat(Float lat) {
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
