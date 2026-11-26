package com.bixww.sl.dto;

import java.util.Date;

public class LatestInstantRainDto {
    private String stcd;   // 测站编码
    private Double drp;    // 瞬时雨量 = 最新时段雨量
    private Date tm;       // 数据时间

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public Double getDrp() {
        return drp;
    }

    public void setDrp(Double drp) {
        this.drp = drp;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }
}
