package com.bixww.stats.vo;

import java.math.BigDecimal;

public class DayavFlowVO {
    private int day;
    private BigDecimal avgQ;

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public BigDecimal getAvgQ() {
        return avgQ;
    }

    public void setAvgQ(BigDecimal avgQ) {
        this.avgQ = avgQ;
    }
}