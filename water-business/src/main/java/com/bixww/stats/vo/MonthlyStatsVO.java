package com.bixww.stats.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MonthlyStatsVO {
    private BigDecimal monthAvg;   // 月平均
    private BigDecimal monthMax;   // 月最高
    private LocalDate monthMaxDate; // 月最高出现日期
    private BigDecimal monthMin;   // 月最低
    private LocalDate monthMinDate; // 月最低出现日期

    public BigDecimal getMonthAvg() {
        return monthAvg;
    }

    public void setMonthAvg(BigDecimal monthAvg) {
        this.monthAvg = monthAvg;
    }

    public BigDecimal getMonthMax() {
        return monthMax;
    }

    public void setMonthMax(BigDecimal monthMax) {
        this.monthMax = monthMax;
    }

    public LocalDate getMonthMaxDate() {
        return monthMaxDate;
    }

    public void setMonthMaxDate(LocalDate monthMaxDate) {
        this.monthMaxDate = monthMaxDate;
    }

    public BigDecimal getMonthMin() {
        return monthMin;
    }

    public void setMonthMin(BigDecimal monthMin) {
        this.monthMin = monthMin;
    }

    public LocalDate getMonthMinDate() {
        return monthMinDate;
    }

    public void setMonthMinDate(LocalDate monthMinDate) {
        this.monthMinDate = monthMinDate;
    }
}