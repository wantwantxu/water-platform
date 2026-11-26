package com.bixww.video.hik.query;

import java.util.List;

public class ResourcesByParamsQuery {

    private List<String> regionIndexCodes;
    private Integer pageNo = 1;
    private Integer pageSize = 500;

    public List<String> getRegionIndexCodes() {
        return regionIndexCodes;
    }

    public void setRegionIndexCodes(List<String> regionIndexCodes) {
        this.regionIndexCodes = regionIndexCodes;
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
