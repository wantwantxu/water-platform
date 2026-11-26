package com.bixww.stats.vo;

import java.util.List;
import java.util.Map;

public class FlowTableResponseVO {
    private Map<Integer, List<DayavFlowVO>> monthlyData;
    private Map<Integer, MonthlyStatsVO> monthlyStats;
    private YearlyStatsVO yearlyStats;

    public Map<Integer, List<DayavFlowVO>> getMonthlyData() {
        return monthlyData;
    }

    public void setMonthlyData(Map<Integer, List<DayavFlowVO>> monthlyData) {
        this.monthlyData = monthlyData;
    }

    public Map<Integer, MonthlyStatsVO> getMonthlyStats() {
        return monthlyStats;
    }

    public void setMonthlyStats(Map<Integer, MonthlyStatsVO> monthlyStats) {
        this.monthlyStats = monthlyStats;
    }

    public YearlyStatsVO getYearlyStats() {
        return yearlyStats;
    }

    public void setYearlyStats(YearlyStatsVO yearlyStats) {
        this.yearlyStats = yearlyStats;
    }
}