package com.bixww.forecast.objects.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 统一预报运行请求
 */
public class FcstRunRequest implements Serializable {
    private Integer planId;
    private Integer modelId;
    private String objectsId;
    /** 上下游预报时间范围 */
    private String startDate;
    private String endDate;
    /** 梯级/马斯京根 */
    private Double initialFlow;
    private Integer totalRainfall;
    private Integer durationHours;
    private Boolean persist = true;
    /** 率定参数写入方案时使用 */
    private List<ParamValue> params;

    public static class ParamValue implements Serializable {
        private String paramName;
        private Double value;
        private Double valueMin;
        private Double valueMax;

        public String getParamName() { return paramName; }
        public void setParamName(String paramName) { this.paramName = paramName; }
        public Double getValue() { return value; }
        public void setValue(Double value) { this.value = value; }
        public Double getValueMin() { return valueMin; }
        public void setValueMin(Double valueMin) { this.valueMin = valueMin; }
        public Double getValueMax() { return valueMax; }
        public void setValueMax(Double valueMax) { this.valueMax = valueMax; }
    }

    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }
    public Integer getModelId() { return modelId; }
    public void setModelId(Integer modelId) { this.modelId = modelId; }
    public String getObjectsId() { return objectsId; }
    public void setObjectsId(String objectsId) { this.objectsId = objectsId; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public Double getInitialFlow() { return initialFlow; }
    public void setInitialFlow(Double initialFlow) { this.initialFlow = initialFlow; }
    public Integer getTotalRainfall() { return totalRainfall; }
    public void setTotalRainfall(Integer totalRainfall) { this.totalRainfall = totalRainfall; }
    public Integer getDurationHours() { return durationHours; }
    public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }
    public Boolean getPersist() { return persist; }
    public void setPersist(Boolean persist) { this.persist = persist; }
    public List<ParamValue> getParams() { return params; }
    public void setParams(List<ParamValue> params) { this.params = params; }
}
