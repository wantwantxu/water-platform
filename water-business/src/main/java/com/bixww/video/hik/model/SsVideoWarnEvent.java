package com.bixww.video.hik.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

public class SsVideoWarnEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private Date tm;
    private String imgUrl;
    private String imgAfterUrl;
    private String eventType;
    private String eventId;
    private String JsonRes;
    private String c1;
    private String c2;
    private String c3;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public String getImgAfterUrl() {
        return imgAfterUrl;
    }

    public void setImgAfterUrl(String imgAfterUrl) {
        this.imgAfterUrl = imgAfterUrl;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getJsonRes() {
        return JsonRes;
    }

    public void setJsonRes(String jsonRes) {
        JsonRes = jsonRes;
    }

    public String getC1() {
        return c1;
    }

    public void setC1(String c1) {
        this.c1 = c1;
    }

    public String getC2() {
        return c2;
    }

    public void setC2(String c2) {
        this.c2 = c2;
    }

    public String getC3() {
        return c3;
    }

    public void setC3(String c3) {
        this.c3 = c3;
    }
}
