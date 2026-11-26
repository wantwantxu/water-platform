package com.bixww.stats.dto;

public class StationDailyRainDto {
    private String stcd;
    private String stnm;
    private String rainDate; // yyyy-MM-dd，表示“日雨量日”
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
