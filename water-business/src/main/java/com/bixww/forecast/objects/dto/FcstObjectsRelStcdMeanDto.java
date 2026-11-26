package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "预报对象关联测站平均数据DTO")
public class FcstObjectsRelStcdMeanDto {
    @Schema(description ="时间", example = "2023-01-01 12:00:00")
    private String tm;

    @Schema(description ="对象ID", example = "obj001")
    private String objectsId;

    @Schema(description ="平均数据", example = "15.5")
    private Double avgData;

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public Double getAvgData() {
        return avgData;
    }

    public void setAvgData(Double avgData) {
        this.avgData = avgData;
    }
}
