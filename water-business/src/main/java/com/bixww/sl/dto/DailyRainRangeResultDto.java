package com.bixww.sl.dto;

import java.util.List;
import java.util.Map;

/**
 * 日雨量区间结果。
 */
public class DailyRainRangeResultDto {
    private List<String> dateColumns;
    private List<Map<String, Object>> rows;

    public List<String> getDateColumns() {
        return dateColumns;
    }

    public void setDateColumns(List<String> dateColumns) {
        this.dateColumns = dateColumns;
    }

    public List<Map<String, Object>> getRows() {
        return rows;
    }

    public void setRows(List<Map<String, Object>> rows) {
        this.rows = rows;
    }
}
