package com.bixww.sl.query;

import java.time.LocalDateTime;
import java.util.List;

public class StationTypeRainfallQuery {
    private LocalDateTime startDate; // 开始时间
    private LocalDateTime endDate;   // 结束时间
    private List<String> sttpList;   // 站类型列表，可选

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public List<String> getSttpList() {
        return sttpList;
    }

    public void setSttpList(List<String> sttpList) {
        this.sttpList = sttpList;
    }
}
