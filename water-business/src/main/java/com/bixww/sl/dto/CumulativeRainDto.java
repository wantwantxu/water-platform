package com.bixww.sl.dto;

/**
 * 累计雨量 DAO 层扁平结果 DTO（内部使用）
 * 每条记录为一个 (站码, 小时窗口, 累计雨量) 三元组
 */
public class CumulativeRainDto {
    /** 站码 */
    private String stcd;
    /** 站名 */
    private String stnm;
    /** 累计小时数（如 1, 3, 6, 9, 12, 24） */
    private Integer hours;
    /** 累计雨量 */
    private Double cumulativeRain;

    public CumulativeRainDto() {}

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

    public Integer getHours() {
        return hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }

    public Double getCumulativeRain() {
        return cumulativeRain;
    }

    public void setCumulativeRain(Double cumulativeRain) {
        this.cumulativeRain = cumulativeRain;
    }
}
