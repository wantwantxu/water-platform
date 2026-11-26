package com.bixww.duty.query;

import java.util.List;

public class StationQuery {
    private String stcd;      // 测站编码
    private String stnm;      // 测站名称（可模糊）
    private List<String> addvnm;    // 行政区名称
    private List<String> rvnm;      // 流域名称
    private List<String> hnnm;      // 河流名称
    private List<String> sttp;      // 站类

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

    public List<String> getAddvnm() {
        return addvnm;
    }

    public void setAddvnm(List<String> addvnm) {
        this.addvnm = addvnm;
    }

    public List<String> getRvnm() {
        return rvnm;
    }

    public void setRvnm(List<String> rvnm) {
        this.rvnm = rvnm;
    }

    public List<String> getHnnm() {
        return hnnm;
    }

    public void setHnnm(List<String> hnnm) {
        this.hnnm = hnnm;
    }

    public List<String> getSttp() {
        return sttp;
    }

    public void setSttp(List<String> sttp) {
        this.sttp = sttp;
    }
}
