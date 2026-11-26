package com.bixww.sl.query;

import java.util.List;

/**
 * 累计雨量查询参数
 * 可动态指定查询哪些小时窗口（如 1,3,6,9,12,24），以及按站码/站类型过滤
 */
public class CumulativeRainQuery {
    /** 要查询的累计小时列表，如 [1, 3, 6] */
    private List<Integer> hours;
    /** 站码列表（可选） */
    private List<String> stcdList;
    /** 站类型列表（可选） */
    private List<String> sttpList;

    public List<Integer> getHours() {
        return hours;
    }

    public void setHours(List<Integer> hours) {
        this.hours = hours;
    }

    public List<String> getStcdList() {
        return stcdList;
    }

    public void setStcdList(List<String> stcdList) {
        this.stcdList = stcdList;
    }

    public List<String> getSttpList() {
        return sttpList;
    }

    public void setSttpList(List<String> sttpList) {
        this.sttpList = sttpList;
    }
}
