package com.bixww.stats.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

public class WaterLevelTableResponseVO {
    private Map<Integer, List<DayavRiverVO>> monthlyData;     // 每月每日数据（原表格主体）
    private Map<Integer, MonthlyStatsVO> monthlyStats;       // 每月极值统计
    private YearlyStatsVO yearlyStats;                       // 全年极值统计

    public Map<Integer, List<DayavRiverVO>> getMonthlyData() {
        return monthlyData;
    }

    public void setMonthlyData(Map<Integer, List<DayavRiverVO>> monthlyData) {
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