package com.bixww.forecast.cascade.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FloodRoutingResult {
    /** 每个站点的逐时演算结果。 */
    private List<NodeRoutingResult> nodeResults = new ArrayList<NodeRoutingResult>();
    /** 计算过程中的告警信息，例如质量守恒超限。 */
    private List<String> warnings = new ArrayList<String>();
    /** 末站综合质量守恒是否通过。 */
    private boolean massBalancePassed = true;
    /** 根站累计入流。 */
    private double cumulativeInflow;
    /** 末站累计出流。 */
    private double cumulativeOutflow;
    /** 全链路末站守恒误差。 */
    private double massBalanceErrorRate;

    @Data
    public static class NodeRoutingResult {
        /** 站点编码。 */
        private String stationCode;
        /** 站点名称。 */
        private String stationName;
        /** 初始库容。 */
        private double initialStorage;
        /** 结束时刻库容。 */
        private double finalStorage;
        /** 结束时刻水位。 */
        private double finalWaterLevel;
        /** 单站质量守恒是否通过。 */
        private boolean massBalancePassed = true;
        /** 单站累计入流。 */
        private double cumulativeInflow;
        /** 单站累计出流。 */
        private double cumulativeOutflow;
        /** 单站守恒误差。 */
        private double massBalanceErrorRate;
        /** 单站逐时结果。 */
        private List<TimeStepResult> timeSteps = new ArrayList<TimeStepResult>();
    }

    @Data
    public static class TimeStepResult {
        /** 时段序号，从 0 开始。 */
        private int stepIndex;
        /** 当前时段入流。 */
        private double qin;
        /** 当前时段出流。 */
        private double qout;
        /** 当前时段结束后的库容。 */
        private double storage;
        /** 当前时段结束后的水位。 */
        private double waterLevel;
        /** 当前时段自动选模使用的波动指标。 */
        private double deltaQ;
        /** 当前时段采用的模型类型。 */
        private String selectedModel;
        /** 是否触发了异常兜底。 */
        private boolean fallbackTriggered;
        /** 对该时段计算过程的说明。 */
        private String note;
    }
}