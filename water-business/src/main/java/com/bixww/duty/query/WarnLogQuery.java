package com.bixww.duty.query;

import com.bixww.xcommon.vo.QueryParam;

import java.util.List;

public class WarnLogQuery extends QueryParam {
    private List<String> warnTypeList;
    private String stcd;
    private String stnm;

    private String startDate;
    private String endDate;

    public List<String> getWarnTypeList() {
        return warnTypeList;
    }

    public void setWarnTypeList(List<String> warnTypeList) {
        this.warnTypeList = warnTypeList;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}