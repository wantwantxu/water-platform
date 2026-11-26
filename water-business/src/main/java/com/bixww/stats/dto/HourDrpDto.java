package com.bixww.stats.dto;

import lombok.Data;

public class HourDrpDto {
    private Integer h;
    private Double drp;

    public Integer getH() {
        return h;
    }

    public void setH(Integer h) {
        this.h = h;
    }

    public Double getDrp() {
        return drp;
    }

    public void setDrp(Double drp) {
        this.drp = drp;
    }
}