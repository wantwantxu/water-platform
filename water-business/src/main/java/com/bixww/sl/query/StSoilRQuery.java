package com.bixww.sl.query;

import java.util.List;

/**
 * 土壤墒情查询对象 ST_SOIL_R
 *
 */
public class StSoilRQuery extends BaseQuery{

    private static final long serialVersionUID = 1L;

    private String stcd;
    private String stnm;
    private String startDate;
    private String endDate;
    private String tm;

    private List<String> stcdList;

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

    public List<String> getStcdList() {
        return stcdList;
    }

    public void setStcdList(List<String> stcdList) {
        this.stcdList = stcdList;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }
}
