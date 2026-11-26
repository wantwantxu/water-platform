package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "方案关联模型和站点请求DTO")
public class PlanRelModelAndStationRequest {
    @Schema(description ="方案ID", name = "方案ID")
    private Integer planId;

    @Schema(description ="模型ID", name = "模型ID")
    private Integer modelId;

    @Schema(description ="对象ID", name = "对象ID")
    private String objectsId;

    @Schema(description ="关联站点列表", name = "关联站点列表")
    private List<FcstPlanRelStation> planRelStationList;

    @Schema(description ="参数列表", name = "参数列表")
    private List<FcstPlanParams> planParamsList;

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

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public List<FcstPlanRelStation> getPlanRelStationList() {
        return planRelStationList;
    }

    public void setPlanRelStationList(List<FcstPlanRelStation> planRelStationList) {
        this.planRelStationList = planRelStationList;
    }

    public List<FcstPlanParams> getPlanParamsList() {
        return planParamsList;
    }

    public void setPlanParamsList(List<FcstPlanParams> planParamsList) {
        this.planParamsList = planParamsList;
    }
}
