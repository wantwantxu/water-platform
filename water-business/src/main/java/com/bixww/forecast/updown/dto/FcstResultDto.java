package com.bixww.forecast.updown.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "预报结果数据DTO")
public class FcstResultDto {
    @Schema(description ="方案ID", name = "方案ID")
    private Integer planId;

    @Schema(description ="模型ID", name = "模型ID")
    private Integer modelId;

    @Schema(description ="站点编码", name = "站点编码")
    private String stcd;

    @Schema(description ="站点名称", name = "站点名称")
    private String stnm;

    @Schema(description ="时间", name = "时间")
    private Date tm;

    @Schema(description ="流量", name = "流量")
    private double q;

    @Schema(description ="水位", name = "水位")
    private double z;

    public FcstResultDto(){

    }

    public FcstResultDto(Integer planId, Integer modelId, String stcd, String stnm, Date tm, double q, double z) {
        this.planId = planId;
        this.modelId = modelId;
        this.stcd = stcd;
        this.stnm = stnm;
        this.tm = tm;
        this.q = q;
        this.z = z;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public double getQ() {
        return q;
    }

    public void setQ(double q) {
        this.q = q;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }
}
