package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "预报方案关联模型参数DTO")
public class FcstPlanRelModelParamsDto {
    @Schema(description ="主键ID", example = "1")
    private Integer id;

    /** 方案名称 */
    @Schema(description ="方案名称", example = "方案1")
    private String planName;

    /** 预报对象ID */
    @Schema(description ="预报对象ID", example = "obj001")
    private String objectsId;

    @Schema(description ="预报对象名称", example = "流域1")
    private String objectsName;

    @Schema(description ="模型ID", example = "1")
    private Integer modelId;

    @Schema(description ="模型名称", example = "模型1")
    private String modelName;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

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

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}
