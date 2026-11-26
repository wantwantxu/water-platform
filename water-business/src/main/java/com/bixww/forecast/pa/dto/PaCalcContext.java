package com.bixww.forecast.pa.dto;


import java.math.BigDecimal;

public class PaCalcContext {
    private Integer planId;
    private String stcd;
    private String calcDate;
    private BigDecimal yesterdayPa;

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getCalcDate() {
        return calcDate;
    }

    public void setCalcDate(String calcDate) {
        this.calcDate = calcDate;
    }

    public BigDecimal getYesterdayPa() {
        return yesterdayPa;
    }

    public void setYesterdayPa(BigDecimal yesterdayPa) {
        this.yesterdayPa = yesterdayPa;
    }
}
