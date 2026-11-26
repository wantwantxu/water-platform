package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "坐标降雨量DTO")
public class XYDrpDto {
    @Schema(description ="测站编码", example = "ST001")
    private String stcd;

    @Schema(description ="X坐标(经度)", example = "116.3")
    private Double x;

    @Schema(description ="Y坐标(纬度)", example = "39.9")
    private Double y;

    @Schema(description ="降雨量(mm)", example = "25.3")
    private Double drp;

    @Schema(description ="时间", example = "2023-01-01 12:00:00")
    private String tm;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getDrp() {
        return drp;
    }

    public void setDrp(Double drp) {
        this.drp = drp;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }
}
