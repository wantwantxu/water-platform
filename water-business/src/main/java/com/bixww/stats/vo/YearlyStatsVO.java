package com.bixww.stats.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class YearlyStatsVO {
    private BigDecimal yearAvg;    // 年平均
    private BigDecimal yearMax;    // 年最高
    private LocalDate yearMaxDate; // 年最高出现日期
    private BigDecimal yearMin;    // 年最低
    private LocalDate yearMinDate; // 年最低出现日期

    public BigDecimal getYearAvg() {
        return yearAvg;
    }

    public void setYearAvg(BigDecimal yearAvg) {
        this.yearAvg = yearAvg;
    }

    public BigDecimal getYearMax() {
        return yearMax;
    }

    public void setYearMax(BigDecimal yearMax) {
        this.yearMax = yearMax;
    }

    public LocalDate getYearMaxDate() {
        return yearMaxDate;
    }

    public void setYearMaxDate(LocalDate yearMaxDate) {
        this.yearMaxDate = yearMaxDate;
    }

    public BigDecimal getYearMin() {
        return yearMin;
    }

    public void setYearMin(BigDecimal yearMin) {
        this.yearMin = yearMin;
    }

    public LocalDate getYearMinDate() {
        return yearMinDate;
    }

    public void setYearMinDate(LocalDate yearMinDate) {
        this.yearMinDate = yearMinDate;
    }
}