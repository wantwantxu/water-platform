package com.bixww.sl.query;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class RiverQueryParam implements Serializable {
    private List<String> stcdList; // 多个站号
    private List<String> sttpList; // 站点类型
    private String stnm;           // 站名模糊搜索
    private LocalDateTime startDate;      // 查询开始时间
    private LocalDateTime endDate;        // 查询结束时间
    private String orderBy;        // 排序字段
    private String orderType;      // ASC / DESC
    private Integer pageNum;       // 分页页码
    private Integer pageSize;      // 分页大小

    public List<String> getStcdList() { return stcdList; }
    public void setStcdList(List<String> stcdList) { this.stcdList = stcdList; }
    public List<String> getSttpList() { return sttpList; }
    public void setSttpList(List<String> sttpList) { this.sttpList = sttpList; }
    public String getStnm() { return stnm; }
    public void setStnm(String stnm) { this.stnm = stnm; }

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

    public String getOrderBy() { return orderBy; }
    public void setOrderBy(String orderBy) { this.orderBy = orderBy; }
    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public Integer getPageNum() { return pageNum; }
    public void setPageNum(Integer pageNum) { this.pageNum = pageNum; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
}
