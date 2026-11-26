package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.OverThresholdVO;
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
 * 洪水超阈值配置转换（起涨～超保）。枯水见 {@link DryThresholdConverter}。
 */
public class OverThresholdConverter {

    public List<ConfigWarnDTO> convertToEntities(OverThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();

        configs.add(createOverConfig(vo, WarnType.Type.WATER_START_RISE, vo.getWaterStartRise(), vo.getWaterVisibleRise()));
        configs.add(createOverConfig(vo, WarnType.Type.WATER_VISIBLE_RISE, vo.getWaterVisibleRise(), vo.getWaterOverWarning()));
        configs.add(createOverConfig(vo, WarnType.Type.WATER_OVER_WARNING, vo.getWaterOverWarning(), vo.getWaterOverGuarantee()));
        configs.add(createOverConfig(vo, WarnType.Type.WATER_OVER_GUARANTEE, vo.getWaterOverGuarantee(), WarnType.MAX_THRESHOLD));

        configs.add(createOverConfig(vo, WarnType.Type.FLOW_START_RISE, vo.getFlowStartRise(), vo.getFlowVisibleRise()));
        configs.add(createOverConfig(vo, WarnType.Type.FLOW_VISIBLE_RISE, vo.getFlowVisibleRise(), vo.getFlowOverWarning()));
        configs.add(createOverConfig(vo, WarnType.Type.FLOW_OVER_WARNING, vo.getFlowOverWarning(), vo.getFlowOverGuarantee()));
        configs.add(createOverConfig(vo, WarnType.Type.FLOW_OVER_GUARANTEE, vo.getFlowOverGuarantee(), WarnType.MAX_THRESHOLD));

        return configs;
    }

    private ConfigWarnDTO createOverConfig(OverThresholdVO vo, WarnType.Type warnType,
                                           Double overThreshold, Double maxThreshold) {
        ConfigWarnDTO config = base(vo, warnType);
        // 空阈值不写 max，避免回读时被当成阈值；双空由 updateAll 删除旧配置
        if (overThreshold != null) {
            config.setThresholdMin(BigDecimal.valueOf(overThreshold));
            if (maxThreshold != null) {
                config.setThresholdMax(BigDecimal.valueOf(maxThreshold));
            }
        }
        return config;
    }

    private ConfigWarnDTO base(OverThresholdVO vo, WarnType.Type warnType) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType.getCode());
        config.setWarnName(warnType.getDesc());
        config.setDuration(0);
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }

    public List<OverThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    OverThresholdVO vo = new OverThresholdVO();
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
                        switch (type) {
                            case WATER_START_RISE:
                                vo.setWaterStartRise(readOver(config));
                                break;
                            case WATER_VISIBLE_RISE:
                                vo.setWaterVisibleRise(readOver(config));
                                break;
                            case WATER_OVER_WARNING:
                                vo.setWaterOverWarning(readOver(config));
                                break;
                            case WATER_OVER_GUARANTEE:
                                vo.setWaterOverGuarantee(readOver(config));
                                break;
                            case FLOW_START_RISE:
                                vo.setFlowStartRise(readOver(config));
                                break;
                            case FLOW_VISIBLE_RISE:
                                vo.setFlowVisibleRise(readOver(config));
                                break;
                            case FLOW_OVER_WARNING:
                                vo.setFlowOverWarning(readOver(config));
                                break;
                            case FLOW_OVER_GUARANTEE:
                                vo.setFlowOverGuarantee(readOver(config));
                                break;
                            default:
                                break;
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private Double readOver(ConfigWarnDTO config) {
        // 超限阈值只认 thresholdMin；未配置保持 null，勿回退 max（下一档/9999）
        return SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin());
    }
}
