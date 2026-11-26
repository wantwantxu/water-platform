package com.bixww.sl.query;

import java.util.List;

public class StationQuery {
    private String stcd;      // 测站编码
    private String stnmLike;      // 测站名称（可模糊）
    private String admauthLike;     // 管理单位（可模糊）
    private String addvnmLike;      // 行政区域（可模糊）
    private String bsnmLike;        // 流域名称（可模糊）
    private List<String> addvnmList;    // 行政区名称
    private List<String> rvnmList;      // 河流名称
    private List<String> hnnmList;      // 水系名称
    private String sttp;          // 站类（单选）
    private List<String> sttpList;      // 站类

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnmLike() {
        return stnmLike;
    }

    public void setStnmLike(String stnmLike) {
        this.stnmLike = stnmLike;
    }

    public String getAdmauthLike() {
        return admauthLike;
    }

    public void setAdmauthLike(String admauthLike) {
        this.admauthLike = admauthLike;
    }

    public String getAddvnmLike() {
        return addvnmLike;
    }

    public void setAddvnmLike(String addvnmLike) {
        this.addvnmLike = addvnmLike;
    }

    public String getBsnmLike() {
        return bsnmLike;
    }

    public void setBsnmLike(String bsnmLike) {
        this.bsnmLike = bsnmLike;
    }

    public List<String> getAddvnmList() {
        return addvnmList;
    }

    public void setAddvnmList(List<String> addvnmList) {
        this.addvnmList = addvnmList;
    }

    public List<String> getRvnmList() {
        return rvnmList;
    }

    public void setRvnmList(List<String> rvnmList) {
        this.rvnmList = rvnmList;
    }

    public List<String> getHnnmList() {
        return hnnmList;
    }

    public void setHnnmList(List<String> hnnmList) {
        this.hnnmList = hnnmList;
    }

    public String getSttp() {
        return sttp;
    }

    public void setSttp(String sttp) {
        this.sttp = sttp;
    }

    public List<String> getSttpList() {
        return sttpList;
    }

    public void setSttpList(List<String> sttpList) {
        this.sttpList = sttpList;
    }
}
