package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.ColorThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.utils.SparkSafeConvertUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ColorThresholdConverter {

    public List<ConfigWarnDTO> convertToEntities(ColorThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        configs.add(createConfig(vo, WarnType.Type.WATER_BLUE.getCode(), 0, vo.getWaterBlueThreshold()));
        configs.add(createConfig(vo, WarnType.Type.WATER_YELLOW.getCode(), 0, vo.getWaterYellowThreshold()));
        configs.add(createConfig(vo, WarnType.Type.WATER_ORANGE.getCode(), 0, vo.getWaterOrangeThreshold()));
        configs.add(createConfig(vo, WarnType.Type.WATER_RED.getCode(), 0, vo.getWaterRedThreshold()));
        configs.add(createConfig(vo, WarnType.Type.FLOW_BLUE.getCode(), 0, vo.getFlowrateBlueThreshold()));
        configs.add(createConfig(vo, WarnType.Type.FLOW_RED.getCode(), 0, vo.getFlowrateRedThreshold()));
        configs.add(createConfig(vo, WarnType.Type.FLOW_ORANGE.getCode(), 0, vo.getFlowrateOrangeThreshold()));
        configs.add(createConfig(vo, WarnType.Type.FLOW_YELLOW.getCode(), 0, vo.getFlowrateYellowThreshold()));
        return configs;
    }

    private ConfigWarnDTO createConfig(ColorThresholdVO vo, String warnType, int duration, Double threshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType);
        config.setDuration(duration);
        if(null != threshold) {
            config.setThresholdMin(new BigDecimal(threshold));
        }
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }


    // 多个后端实体 → 前端VO
    public List<ColorThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        // 按stcd分组
        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        // 转换为前端VO列表
        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    ColorThresholdVO vo = new ColorThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());

                    stationConfigs.forEach(config -> {
                        String warnType = config.getWarnType();
                        WarnType.Type type = WarnType.Type.valueOf(warnType.toUpperCase());
                        switch (type) {
                            case WATER_BLUE:
                                vo.setWaterBlueThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case WATER_YELLOW:
                                vo.setWaterYellowThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case WATER_ORANGE:
                                vo.setWaterOrangeThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case WATER_RED:
                                vo.setWaterRedThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case FLOW_BLUE:
                                vo.setFlowrateBlueThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case FLOW_YELLOW:
                                vo.setFlowrateYellowThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case FLOW_ORANGE:
                                vo.setFlowrateOrangeThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case FLOW_RED:
                                vo.setFlowrateRedThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            default:
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }
}