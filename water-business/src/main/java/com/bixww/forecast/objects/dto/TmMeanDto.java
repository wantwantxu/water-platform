package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


/**
 * 流域面平均
 */
@Schema(description = "流域面平均数据DTO")
public class TmMeanDto {
    @Schema(description ="时间", example = "2023-01-01 12:00:00")
    private String tm;

    @Schema(description ="平均值", example = "15.5")
    private Double mean;


    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public Double getMean() {
        return mean;
    }

    public void setMean(Double mean) {
        this.mean = mean;
    }
}
