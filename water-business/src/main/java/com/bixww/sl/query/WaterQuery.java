package com.bixww.sl.query;

import java.time.LocalDateTime;
import java.util.List;

public class WaterQuery {
    private String stcd;
    private String stnmLike;
    private String sttp;
    private List<String> sttpList;
    //分类代码/行业代码/区域代码
    private String comments;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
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


    public String getStnmLike() {
        return stnmLike;
    }

    public void setStnmLike(String stnmLike) {
        this.stnmLike = stnmLike;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
