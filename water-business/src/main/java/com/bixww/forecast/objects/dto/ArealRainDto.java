package com.bixww.forecast.objects.dto;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "面雨量数据传输对象")
public class ArealRainDto {
    @Schema(description ="时间标识，小时或天的字符串形式", example = "2023-01-01 12:00:00")
    private String tm;      // 小时或天，字符串形式

    @Schema(description ="面雨量数值", example = "25.5")
    private Double arealDrp; // 面雨量

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public Double getArealDrp() {
        return arealDrp;
    }

    public void setArealDrp(Double arealDrp) {
        this.arealDrp = arealDrp;
    }
}
