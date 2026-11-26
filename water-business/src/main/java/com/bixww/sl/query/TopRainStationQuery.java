package com.bixww.sl.query;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

public class TopRainStationQuery {
    private LocalDateTime startDate; // 开始时间
    private LocalDateTime endDate;   // 结束时间
    private Double threshold;        // 超警戒阈值
    private Integer row;             // 查询 TOP N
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

    public Double getThreshold() {
        return threshold;
    }

    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }

    public Integer getRow() {
        return row;
    }

    public void setRow(Integer row) {
        this.row = row;
    }

    public List<String> getSttpList() {
        return sttpList;
    }

    public void setSttpList(List<String> sttpList) {
        this.sttpList = sttpList;
    }
}
