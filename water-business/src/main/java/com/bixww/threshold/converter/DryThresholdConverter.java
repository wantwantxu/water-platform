package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.DryThresholdVO;
import com.bixww.duty.config.ThresholdFields;
import com.bixww.duty.config.WarnType;
import com.bixww.utils.SparkSafeConvertUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 枯水四级配置转换。偏低类阈值只写 {@code thresholdMax}，判定 value ≤ max。
 */
public class DryThresholdConverter {

    public List<ConfigWarnDTO> convertToEntities(DryThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        configs.add(createUnderConfig(vo, WarnType.Type.WATER_DRY_RED, vo.getWaterDryRed()));
        configs.add(createUnderConfig(vo, WarnType.Type.WATER_DRY_ORANGE, vo.getWaterDryOrange()));
        configs.add(createUnderConfig(vo, WarnType.Type.WATER_DRY_YELLOW, vo.getWaterDryYellow()));
        configs.add(createUnderConfig(vo, WarnType.Type.WATER_DRY, vo.getWaterDry()));

        configs.add(createUnderConfig(vo, WarnType.Type.FLOW_DRY_RED, vo.getFlowDryRed()));
        configs.add(createUnderConfig(vo, WarnType.Type.FLOW_DRY_ORANGE, vo.getFlowDryOrange()));
        configs.add(createUnderConfig(vo, WarnType.Type.FLOW_DRY_YELLOW, vo.getFlowDryYellow()));
        configs.add(createUnderConfig(vo, WarnType.Type.FLOW_DRY, vo.getFlowDry()));
        return configs;
    }

    private ConfigWarnDTO createUnderConfig(DryThresholdVO vo, WarnType.Type warnType, Double underThreshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType.getCode());
        config.setWarnName(warnType.getDesc());
        config.setDuration(0);
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        config.setThresholdMin(null);
        if (underThreshold != null) {
            config.setThresholdMax(BigDecimal.valueOf(underThreshold));
        }
        return config;
    }

    public List<DryThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    DryThresholdVO vo = new DryThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());

                    stationConfigs.forEach(config -> {
                        WarnType.Type type;
                        try {
                            type = WarnType.Type.valueOf(config.getWarnType().toUpperCase(Locale.ROOT));
                        } catch (Exception e) {
                            return;
                        }
                        Double under = readUnder(config);
                        switch (type) {
                            case WATER_DRY:
                                vo.setWaterDry(under);
                                break;
                            case WATER_DRY_YELLOW:
                                vo.setWaterDryYellow(under);
                                break;
                            case WATER_DRY_ORANGE:
                                vo.setWaterDryOrange(under);
                                break;
                            case WATER_DRY_RED:
                                vo.setWaterDryRed(under);
                                break;
                            case FLOW_DRY:
                                vo.setFlowDry(under);
                                break;
                            case FLOW_DRY_YELLOW:
                                vo.setFlowDryYellow(under);
                                break;
                            case FLOW_DRY_ORANGE:
                                vo.setFlowDryOrange(under);
                                break;
                            case FLOW_DRY_RED:
                                vo.setFlowDryRed(under);
                                break;
                            default:
                                break;
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private Double readUnder(ConfigWarnDTO config) {
        return SparkSafeConvertUtil.safeGetDouble(
                ThresholdFields.resolveUnderLimit(config.getThresholdMin(), config.getThresholdMax()));
    }
}
