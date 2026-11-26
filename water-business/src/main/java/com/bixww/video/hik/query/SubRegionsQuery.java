package com.bixww.video.hik.query;

import java.util.List;

public class SubRegionsQuery {

    private Integer pageNo = 1;

    private Integer pageSize = 20;

    private Integer total=500;

    private List<String> regionIndexCode;

    public List<String> getRegionIndexCode() {
        return regionIndexCode;
    }

    public void setRegionIndexCode(List<String> regionIndexCode) {
        this.regionIndexCode = regionIndexCode;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
