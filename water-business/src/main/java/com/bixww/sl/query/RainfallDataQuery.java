package com.bixww.sl.query;

import java.time.LocalDateTime;
import java.util.List;

public class RainfallDataQuery {
    private Integer intv;               //时段长，有0.05/1
    private List<String> stcdList;        // 站码
    private LocalDateTime startDate; // 开始时间
    private LocalDateTime endDate;   // 结束时间

    public Integer getIntv() {
        return intv;
    }

    public void setIntv(Integer intv) {
        this.intv = intv;
    }

    public List<String> getStcdList() {
        return stcdList;
    }

    public void setStcdList(List<String> stcdList) {
        this.stcdList = stcdList;
    }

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
