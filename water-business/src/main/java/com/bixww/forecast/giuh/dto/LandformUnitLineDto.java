package com.bixww.forecast.giuh.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "地貌单位线DTO")
public class LandformUnitLineDto {
    @Schema(description ="时间(t)", example = "1.0")
    private double t;

    @Schema(description ="单位线纵坐标值(iuh)", example = "0.5")
    private double iuh;

    public LandformUnitLineDto() {
    }

    public LandformUnitLineDto(double t, double iuh) {
        this.t = t;
        this.iuh = iuh;
    }

    public double getT() {
        return t;
    }

    public void setT(double t) {
        this.t = t;
    }

    public double getIuh() {
        return iuh;
    }

    public void setIuh(double iuh) {
        this.iuh = iuh;
    }
}
