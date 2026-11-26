package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "预报方案关联站点DTO")
public class FcstPlanRelStation {
    @Schema(description ="站点编码", name = "站点编码")
    private String stcd;

    @Schema(description ="权重", name = "权重")
    private Double weight;

    @Schema(description ="站点名称", name = "站点名称")
    private String stnm;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }
}
