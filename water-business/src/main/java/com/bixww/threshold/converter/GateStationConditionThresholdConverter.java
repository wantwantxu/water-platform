package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.GateStationConditionThresholdVO;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 闸站工况阈值转换。
 * <p>
 * 比较符编码（写入 threshold_min / threshold_max），与 {@link com.bixww.duty.config.ThresholdFields} 一致：
 * <ul>
 *   <li>gt(＞)：min=阈值，max=null → 实测 ＞ 阈值报警</li>
 *   <li>lt(＜)：min=null，max=阈值 → 实测 ＜ 阈值报警</li>
 *   <li>between(中间值/区间外)：min=下限，max=上限 → 实测不在[min,max]内报警</li>
 * </ul>
 * 兼容旧数据：min 有值且 max≈9999 → 视为 gt。
 */
public class GateStationConditionThresholdConverter {

    public static final String OP_GT = "gt";
    public static final String OP_LT = "lt";
    public static final String OP_BETWEEN = "between";
    private static final double LEGACY_MAX = 9000d;

    public List<ConfigWarnDTO> convertToEntities(GateStationConditionThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        ConfigWarnDTO voltage = createMetricConfig(vo, WarnTypeEnum.Type.VOLTAGE_OVER_THRESHOLD,
                vo.getVoltageOperator(), vo.getVoltageThreshold(),
                vo.getVoltageThresholdMin(), vo.getVoltageThresholdMax());
        if (voltage != null) {
            configs.add(voltage);
        }
        ConfigWarnDTO current = createMetricConfig(vo, WarnTypeEnum.Type.CURRENT_OVER_THRESHOLD,
                vo.getCurrentOperator(), vo.getCurrentThreshold(),
                vo.getCurrentThresholdMin(), vo.getCurrentThresholdMax());
        if (current != null) {
            configs.add(current);
        }
        ConfigWarnDTO gateOpen = createMetricConfig(vo, WarnTypeEnum.Type.GATE_OPEN_OVER_THRESHOLD,
                vo.getGateOpenOperator(), vo.getGateOpenThreshold(),
                vo.getGateOpenThresholdMin(), vo.getGateOpenThresholdMax());
        if (gateOpen != null) {
            configs.add(gateOpen);
        }
        return configs;
    }

    private ConfigWarnDTO createMetricConfig(GateStationConditionThresholdVO vo,
                                             WarnTypeEnum.Type warnType,
                                             String operator,
                                             Double single,
                                             Double min,
                                             Double max) {
        String op = normalizeOperator(operator);
        BigDecimal thresholdMin = null;
        BigDecimal thresholdMax = null;

        if (OP_BETWEEN.equals(op)) {
            if (min == null && max == null) {
                return null;
            }
            if (min != null) {
                thresholdMin = BigDecimal.valueOf(min);
            }
            if (max != null) {
                thresholdMax = BigDecimal.valueOf(max);
            }
        } else if (OP_LT.equals(op)) {
            if (single == null) {
                return null;
            }
            thresholdMax = BigDecimal.valueOf(single);
        } else {
            // 默认 gt
            if (single == null) {
                return null;
            }
            thresholdMin = BigDecimal.valueOf(single);
        }

        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType.getCode());
        config.setWarnName(warnType.getDesc());
        config.setDuration(0);
        config.setThresholdMin(thresholdMin);
        config.setThresholdMax(thresholdMax);
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }

    private String normalizeOperator(String operator) {
        if (!StringUtils.isNotBlank(operator)) {
            return OP_GT;
        }
        String op = operator.trim().toLowerCase();
        if (OP_LT.equals(op) || OP_BETWEEN.equals(op) || OP_GT.equals(op)) {
            return op;
        }
        return OP_GT;
    }

    public List<GateStationConditionThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    GateStationConditionThresholdVO vo = new GateStationConditionThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());
                    // 默认比较符，避免前端空值
                    vo.setVoltageOperator(OP_GT);
                    vo.setCurrentOperator(OP_GT);
                    vo.setGateOpenOperator(OP_GT);

                    stationConfigs.forEach(config -> {
                        String warnType = config.getWarnType();
                        MetricParsed parsed = parseMetric(config.getThresholdMin(), config.getThresholdMax());
                        if (WarnTypeEnum.Type.VOLTAGE_OVER_THRESHOLD.getCode().equals(warnType)) {
                            applyVoltage(vo, parsed);
                        } else if (WarnTypeEnum.Type.CURRENT_OVER_THRESHOLD.getCode().equals(warnType)) {
                            applyCurrent(vo, parsed);
                        } else if (WarnTypeEnum.Type.GATE_OPEN_OVER_THRESHOLD.getCode().equals(warnType)) {
                            applyGateOpen(vo, parsed);
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private void applyVoltage(GateStationConditionThresholdVO vo, MetricParsed p) {
        vo.setVoltageOperator(p.operator);
        vo.setVoltageThreshold(p.single);
        vo.setVoltageThresholdMin(p.min);
        vo.setVoltageThresholdMax(p.max);
    }

    private void applyCurrent(GateStationConditionThresholdVO vo, MetricParsed p) {
        vo.setCurrentOperator(p.operator);
        vo.setCurrentThreshold(p.single);
        vo.setCurrentThresholdMin(p.min);
        vo.setCurrentThresholdMax(p.max);
    }

    private void applyGateOpen(GateStationConditionThresholdVO vo, MetricParsed p) {
        vo.setGateOpenOperator(p.operator);
        vo.setGateOpenThreshold(p.single);
        vo.setGateOpenThresholdMin(p.min);
        vo.setGateOpenThresholdMax(p.max);
    }

    private MetricParsed parseMetric(BigDecimal minBd, BigDecimal maxBd) {
        MetricParsed p = new MetricParsed();
        Double min = safeGetDouble(minBd);
        Double max = safeGetDouble(maxBd);
        if (min != null && max != null && max < LEGACY_MAX) {
            p.operator = OP_BETWEEN;
            p.min = min;
            p.max = max;
            return p;
        }
        if (min != null && (max == null || max >= LEGACY_MAX)) {
            p.operator = OP_GT;
            p.single = min;
            return p;
        }
        if (max != null && min == null) {
            p.operator = OP_LT;
            p.single = max;
            return p;
        }
        if (min != null) {
            p.operator = OP_GT;
            p.single = min;
            return p;
        }
        p.operator = OP_GT;
        return p;
    }

    public static Double safeGetDouble(BigDecimal v) {
        if (v == null) {
            return null;
        }
        return v.doubleValue();
    }

    private static class MetricParsed {
        String operator = OP_GT;
        Double single;
        Double min;
        Double max;
    }
}
