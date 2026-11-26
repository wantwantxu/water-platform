package com.bixww.video.hik.query;

import lombok.Data;

public class RegionIndexCodeQuery {
    private int pageSize;
    private int pageNo;

    public RegionIndexCodeQuery(int pageSize, int pageNo) {
        this.pageSize = pageSize;
        this.pageNo = pageNo;
    }

    public RegionIndexCodeQuery() {
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }
}
