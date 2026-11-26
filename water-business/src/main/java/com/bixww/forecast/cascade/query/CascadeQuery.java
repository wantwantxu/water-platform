package com.bixww.forecast.cascade.query;

public class CascadeQuery {
    /** 根站对象编码，作为整个级联拓扑的起算点。 */
    private String rootObjectsId;
    /** 方案 ID，用于读取 Muskingum 与调度参数。 */
    private Integer planId;

    /** 用户指定的首时刻入流。若为空，则由默认产流过程和实测信息共同决定。 */
    private Double initialFlow;
    /** 总降雨量，用于构造根站默认入流过程。 */
    private Integer totalRainfall;
    /** 降雨历时或计算时长，单位小时。 */
    private Integer durationHours;

    /** 自动选模阈值，deltaQ 超过该值时转为水量平衡 + 调度。 */
    private Double modelSwitchThreshold;
    /** 出流变化率限制，例如 0.3 代表相邻时段最大变化 ±30%。 */
    private Double maxChangeRate;
    /** 是否开启质量守恒校验。 */
    private Boolean enableMassBalanceCheck;
    /** 质量守恒误差容忍度，例如 0.05 代表允许 5% 偏差。 */
    private Double massBalanceTolerance;

    public String getRootObjectsId() {
        return rootObjectsId;
    }

    public void setRootObjectsId(String rootObjectsId) {
        this.rootObjectsId = rootObjectsId;
    }

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public Double getInitialFlow() {
        return initialFlow;
    }

    public void setInitialFlow(Double initialFlow) {
        this.initialFlow = initialFlow;
    }

    public Integer getTotalRainfall() {
        return totalRainfall;
    }

    public void setTotalRainfall(Integer totalRainfall) {
        this.totalRainfall = totalRainfall;
    }

    public Integer getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Integer durationHours) {
        this.durationHours = durationHours;
    }

    public Double getModelSwitchThreshold() {
        return modelSwitchThreshold;
    }

    public void setModelSwitchThreshold(Double modelSwitchThreshold) {
        this.modelSwitchThreshold = modelSwitchThreshold;
    }

    public Double getMaxChangeRate() {
        return maxChangeRate;
    }

    public void setMaxChangeRate(Double maxChangeRate) {
        this.maxChangeRate = maxChangeRate;
    }

    public Boolean getEnableMassBalanceCheck() {
        return enableMassBalanceCheck;
    }

    public void setEnableMassBalanceCheck(Boolean enableMassBalanceCheck) {
        this.enableMassBalanceCheck = enableMassBalanceCheck;
    }

    public Double getMassBalanceTolerance() {
        return massBalanceTolerance;
    }

    public void setMassBalanceTolerance(Double massBalanceTolerance) {
        this.massBalanceTolerance = massBalanceTolerance;
    }
}
