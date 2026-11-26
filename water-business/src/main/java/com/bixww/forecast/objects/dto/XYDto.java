package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "坐标点DTO")
public class XYDto {
    @Schema(description ="X坐标(经度)", example = "116.3")
    private Float x;

    @Schema(description ="Y坐标(纬度)", example = "39.9")
    private Float y;

    public XYDto(Float x, Float y) {
        this.x = x;
        this.y = y;
    }

    public Float getX() {
        return x;
    }

    public void setX(Float x) {
        this.x = x;
    }

    public Float getY() {
        return y;
    }

    public void setY(Float y) {
        this.y = y;
    }

    @Override
    public boolean equals(Object c) {
        if(null == c){
            return false;
        }
        XYDto xyDto = (XYDto)c;
        if (x.doubleValue() == xyDto.getX().doubleValue() && y.doubleValue() == xyDto.getY().doubleValue()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return getY().hashCode() + getX().hashCode();
    }
}
