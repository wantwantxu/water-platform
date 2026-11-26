package com.bixww.forecast.objects.dto;

import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;

import java.io.Serializable;

public class FcstSaveContext implements Serializable {

    /** 方案ID */
    private Integer planId;

    /** 模型ID */
    private Integer modelId;

    /** 流域或对象ID */
    private String objectsId;

    /** 步长（小时） */
    private int dtHours = 1;

    private RunoffConcentrationResult result;

    public FcstSaveContext() {
    }

    public FcstSaveContext(Integer planId, Integer modelId, String objectsId) {
        this.planId = planId;
        this.modelId = modelId;
        this.objectsId = objectsId;
    }

    public FcstSaveContext(Integer planId, Integer modelId, String objectsId, int dtHours) {
        this.planId = planId;
        this.modelId = modelId;
        this.objectsId = objectsId;
        this.dtHours = dtHours;
    }

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public Integer getModelId() {
        return modelId;
    }

    public String getObjectsId() {
        return objectsId;
    }

    public int getDtHours() {
        return dtHours;
    }

    public void setDtHours(int dtHours) {
        this.dtHours = dtHours;
    }

    public RunoffConcentrationResult getResult() {
        return result;
    }

    public void setResult(RunoffConcentrationResult result) {
        this.result = result;
    }
}
