package com.bixww.duty.config;

import com.bixww.threshold.model.SsConfigWarn;

import java.math.BigDecimal;

/**
 * {@code ss_config_warn.threshold_min / threshold_max} 字段语义约定。
 *
 * <pre>
 * ┌──────────────┬─────────────────┬────────────────────────────┐
 * │ 比较语义      │ 存字段           │ 判定                         │
 * ├──────────────┼─────────────────┼────────────────────────────┤
 * │ 超限 / 大于   │ threshold_min   │ value &gt; min（或 ≥）          │
 * │ 偏低 / 小于   │ threshold_max   │ value &lt; max（或 ≤）          │
 * │ 区间          │ min + max       │ min &lt; value &lt; max           │
 * │ 非比较参数    │ 勿占用比较语义；电站正常蓄水位过渡期可借 max │
 * └──────────────┴─────────────────┴────────────────────────────┘
 * </pre>
 *
 * <p>闸门工况 {@code GateStationConditionThresholdConverter}（gt→min / lt→max）为范本。</p>
 */
public final class ThresholdFields {

    private ThresholdFields() {
    }

    /**
     * 解析「超限/大于」阈值：优先 thresholdMin；兼容仅写了 max 的脏数据。
     * <p>注意：若 max 存的是非比较参数（如电站正常蓄水位），调用方勿回落 max，应只读 min。</p>
     */
    public static BigDecimal resolveOverLimit(SsConfigWarn cfg) {
        if (cfg == null) {
            return null;
        }
        if (cfg.getThresholdMin() != null) {
            return cfg.getThresholdMin();
        }
        return cfg.getThresholdMax();
    }

    /**
     * 解析「偏低/小于」阈值：优先 thresholdMax；兼容迁移前写在 min、或 max=9999 占位的旧数据。
     */
    public static BigDecimal resolveUnderLimit(SsConfigWarn cfg) {
        if (cfg == null) {
            return null;
        }
        BigDecimal max = cfg.getThresholdMax();
        BigDecimal min = cfg.getThresholdMin();
        if (max != null && max.compareTo(BigDecimal.valueOf(WarnType.MAX_THRESHOLD)) >= 0) {
            return min;
        }
        if (max != null) {
            return max;
        }
        return min;
    }

    /**
     * 从 DTO 两侧取值解析偏低阈值（无实体时用）。
     */
    public static BigDecimal resolveUnderLimit(BigDecimal thresholdMin, BigDecimal thresholdMax) {
        if (thresholdMax != null && thresholdMax.compareTo(BigDecimal.valueOf(WarnType.MAX_THRESHOLD)) >= 0) {
            return thresholdMin;
        }
        if (thresholdMax != null) {
            return thresholdMax;
        }
        return thresholdMin;
    }
}
