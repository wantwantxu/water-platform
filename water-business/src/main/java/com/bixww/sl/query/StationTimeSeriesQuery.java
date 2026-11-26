package com.bixww.sl.query;

import java.time.LocalDateTime;
import java.util.List;

public class StationTimeSeriesQuery {
    /** 单站编码（hydrolink 传 stcd=xxx） */
    private String stcd;
    private List<String> stcdList;              // 站码列表
    private List<String> sttpList;           // 站点类型列表
    private LocalDateTime startDate;  // 查询开始时间
    private LocalDateTime endDate;    // 查询结束时间

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public List<String> getStcdList() {
        return stcdList;
    }

    public void setStcdList(List<String> stcdList) {
        this.stcdList = stcdList;
    }

    public List<String> getSttpList() { return sttpList; }
    public void setSttpList(List<String> sttpList) { this.sttpList = sttpList; }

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
}
