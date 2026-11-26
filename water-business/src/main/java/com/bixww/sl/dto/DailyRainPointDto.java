package com.bixww.sl.dto;

/**
 * 单站单日雨量记录。
 */
public class DailyRainPointDto {
    private String stcd;
    private String stnm;
    private String rainDate;
    private Double dailyRain;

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

    public String getRainDate() {
        return rainDate;
    }

    public void setRainDate(String rainDate) {
        this.rainDate = rainDate;
    }

    public Double getDailyRain() {
        return dailyRain;
    }

    public void setDailyRain(Double dailyRain) {
        this.dailyRain = dailyRain;
    }
}
