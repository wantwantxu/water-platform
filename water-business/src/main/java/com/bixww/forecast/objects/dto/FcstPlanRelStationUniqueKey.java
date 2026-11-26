package com.bixww.forecast.objects.dto;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "预报方案关联站点唯一键DTO")
public class FcstPlanRelStationUniqueKey {
    @Schema(description ="对象ID", name = "对象ID")
    private String objectsId;

    @Schema(description ="方案ID", name = "方案ID")
    private Integer planId;

    @Schema(description ="模型ID", name = "模型ID")
    private Integer modelId;

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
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
