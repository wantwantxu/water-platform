package com.bixww.forecast.stationstatus.query;

import java.util.List;

/**
 * 电站数据存在状态查询对象。
 */
public class StationDataStatusQuery {
    /** 电站编码，非必填；为空时查询全部站点。 */
    private String stcd;
    /** 测站类型列表，非必填；为空时默认查询水电站。 */
    private List<String> sttpList;
    /** 近 N 小时查询窗口，默认 24 小时。 */
    private Integer recentHours;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public List<String> getSttpList() {
        return sttpList;
    }

    public void setSttpList(List<String> sttpList) {
        this.sttpList = sttpList;
    }

    public Integer getRecentHours() {
        return recentHours;
    }

    public void setRecentHours(Integer recentHours) {
        this.recentHours = recentHours;
    }
}