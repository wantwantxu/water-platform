package com.bixww.forecast.objects.query;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;


@Schema(description = "预报方案结果查询条件")
public class FcstPlanResultsQuery {

    @Schema(description ="对象ID", name = "对象ID")
    private String objectsId;

    @Schema(description ="方案ID", name = "方案ID")
    private Integer planId;

    @Schema(description ="模型ID", name = "模型ID")
    private Integer modelId;

    @Schema(description ="开始时间", name = "开始时间")
    private LocalDateTime stm;

    @Schema(description ="结束时间", name = "结束时间")
    private LocalDateTime etm;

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

    public LocalDateTime getStm() {
        return stm;
    }

    public void setStm(LocalDateTime stm) {
        this.stm = stm;
    }

    public LocalDateTime getEtm() {
        return etm;
    }

    public void setEtm(LocalDateTime etm) {
        this.etm = etm;
    }
}
