package com.bixww.forecast.cascade.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FloodRoutingRequest {
    /**
     * 首站入流过程线。
     *
     * 该序列由服务层根据根站查询参数组装，作为整个串联传播的起始边界条件。
     */
    private List<Double> inflowSeries = new ArrayList<Double>();

    /**
     * 串联站点，按上游到下游顺序传入。
     *
     * 当前版本按线性串联结构实现，多站传播时上一站的出流将作为下一站的入流。
     */
    private List<StationNode> stationNodes = new ArrayList<StationNode>();

    /**
     * 全局引擎选项。
     *
     * 主要控制自动选模阈值、变化率限制以及质量守恒校验开关。
     */
    private EngineOptions options = new EngineOptions();

    @Data
    public static class StationNode {
        /** 测站编码。 */
        private String stationCode;
        /** 测站名称，仅用于结果展示和日志定位。 */
        private String stationName;
        /** 是否为控制节点，控制节点优先走水量平衡 + 调度。 */
        private boolean controlNode;
        /** Muskingum 参数。 */
        private MuskingumConfig muskingum = new MuskingumConfig();
        /** 调度和水位库容线性关系参数。 */
        private DispatchConfig dispatch = new DispatchConfig();
        /** 节点初始状态，包括初始库容、水位和前一时段流量。 */
        private NodeState initialState = new NodeState();
    }

    @Data
    public static class MuskingumConfig {
        /** 储蓄常数。 */
        private double k;
        /** 加权系数，通常取值区间 [0, 0.5]。 */
        private double x;
        /** 计算步长，单位与 K 保持一致，当前按小时使用。 */
        private double dt = 1.0D;
    }

    @Data
    public static class DispatchConfig {
        /** 调度公式 Qin 系数。 */
        private double a;
        /** 调度公式水位偏离系数。 */
        private double b;
        /** 调度参考水位。 */
        private double z0;
        /** 允许最小下泄流量。 */
        private double qMin;
        /** 调度公式内部限幅上界。 */
        private double qMax = Double.MAX_VALUE;
        /** 统一容错阶段的总限幅上界。 */
        private double qMaxLimit = Double.MAX_VALUE;

        /**
         * 线性水位库容关系斜率。
         *
         * 采用线性近似：Z = storageToLevelSlope * S + storageToLevelIntercept
         */
        private double storageToLevelSlope;
        /** 线性水位库容关系截距。 */
        private double storageToLevelIntercept;
    }

    @Data
    public static class NodeState {
        /** 初始库容。 */
        private double storage;
        /** 初始水位。 */
        private double waterLevel;
        /** 前一时段入流，用于 Muskingum 初值。 */
        private double previousQin;
        /** 前一时段出流，用于 Muskingum 初值和变化率约束。 */
        private double previousQout;
    }

    @Data
    public static class EngineOptions {
        /**
         * 自动选模阈值。
         *
         * 计算公式：deltaQ = |Qout_prev - Qin| / max(Qin, 1e-6)
         */
        private double modelSwitchThreshold = 0.2D;

        /**
         * 出流变化率限制，默认 ±30%。
         *
         * 用于防止计算结果出现不合理的骤增或骤减。
         */
        private double maxChangeRate = 0.3D;

        /**
         * 是否启用质量守恒校验。
         *
         * 若启用，则每个站点都会对累计入流、累计出流和库容变化进行闭合检查。
         */
        private boolean enableMassBalanceCheck = true;

        /**
         * 质量守恒误差容忍度，默认 5%。
         *
         * 当误差超过该值时，结果会被标记为未通过，并写入 warnings。
         */
        private double massBalanceTolerance = 0.05D;
    }
}