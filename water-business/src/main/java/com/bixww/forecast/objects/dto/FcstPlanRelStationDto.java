package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "预报方案关联测站DTO")
public class FcstPlanRelStationDto {
    @Schema(description ="对象ID", example = "obj001")
    private String objectsId;

    @Schema(description ="对象名称", example = "流域1")
    private String objectsName;

    @Schema(description ="方案ID", example = "1")
    private Integer planId;

    @Schema(description ="模型ID", example = "1")
    private Integer modelId;

    @Schema(description ="测站编码", example = "ST001")
    private String stcd;

    @Schema(description ="测站名称", example = "测站1")
    private String stnm;

    @Schema(description ="测站类型", example = "RR")
    private String sttp;

    @Schema(description ="经度", example = "116.3")
    private Double lgtd;

    @Schema(description ="纬度", example = "39.9")
    private Double lttd;

    @Schema(description ="权重", example = "0.5")
    private Double weight;

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public String getObjectsName() {
        return objectsName;
    }

    public void setObjectsName(String objectsName) {
        this.objectsName = objectsName;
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

    public String getSttp() {
        return sttp;
    }

    public void setSttp(String sttp) {
        this.sttp = sttp;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getLgtd() {
        return lgtd;
    }

    public void setLgtd(Double lgtd) {
        this.lgtd = lgtd;
    }

    public Double getLttd() {
        return lttd;
    }

    public void setLttd(Double lttd) {
        this.lttd = lttd;
    }
}
