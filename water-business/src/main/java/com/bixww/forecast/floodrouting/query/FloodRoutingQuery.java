package com.bixww.forecast.floodrouting.query;

import java.util.List;

/**
 * 多电站河道洪水传播查询对象。
 */
public class FloodRoutingQuery {

    /** 根站对象编码，作为整条传播链路的起算节点。 */
    private String rootObjectsId;

    /** 方案 ID，用于读取 Muskingum 与调度参数。 */
    private Integer planId;

    /** 用户指定的首时刻入流。 */
    private Double initialFlow;

    /** 总降雨量，用于构造默认入流过程。 */
    private Integer totalRainfall;

    /** 预报时长，单位小时。 */
    private Integer durationHours;

    /** 节点流量自定义调整参数列表。 */
    private List<AdjustParam> adjustParams;

    /** 输出时间步长（分钟），支持 60（小时）和 10（10分钟），默认 60。 */
    private Integer timeStepMinutes;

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

    public List<AdjustParam> getAdjustParams() {
        return adjustParams;
    }

    public void setAdjustParams(List<AdjustParam> adjustParams) {
        this.adjustParams = adjustParams;
    }

    public Integer getTimeStepMinutes() {
        return timeStepMinutes;
    }

    public void setTimeStepMinutes(Integer timeStepMinutes) {
        this.timeStepMinutes = timeStepMinutes;
    }
}