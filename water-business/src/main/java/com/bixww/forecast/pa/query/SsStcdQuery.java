package com.bixww.forecast.pa.query;

public class SsStcdQuery {

    private String id;
    /**
     * 测站编码
     */
    private String stcd;
    /**
     * 测站名称
     */
    private String stnm;
    /**
     * k值
     */
    private String kValue;

    /**
     * 最大值
     */
    private String maxValue;

    /**
     * 日期
     */
    private String tm;

    /**
     * 雨量
     */
    private String rain;

    /**
     * pa值
     */
    private String paValue;

    private String startDate;
    private String endDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getkValue() {
        return kValue;
    }

    public void setkValue(String kValue) {
        this.kValue = kValue;
    }

    public String getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(String maxValue) {
        this.maxValue = maxValue;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public String getRain() {
        return rain;
    }

    public void setRain(String rain) {
        this.rain = rain;
    }

    public String getPaValue() {
        return paValue;
    }

    public void setPaValue(String paValue) {
        this.paValue = paValue;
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


    @Override
    public String toString() {
        return "SsStcdQuery{" +
                "id='" + id + '\'' +
                ", stcd='" + stcd + '\'' +
                ", stnm='" + stnm + '\'' +
                ", kValue='" + kValue + '\'' +
                ", maxValue='" + maxValue + '\'' +
                ", tm='" + tm + '\'' +
                ", rain='" + rain + '\'' +
                ", paValue='" + paValue + '\'' +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                '}';
    }
}
