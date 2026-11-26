package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.RainfallThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.utils.SparkSafeConvertUtil;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class RainfallThresholdConverter {
    
    public List<ConfigWarnDTO> convertToEntities(RainfallThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        // 转换1小时阈值
        configs.add(createConfig(vo, WarnType.Type.RAIN_OVER_1H, 1, vo.getOneHourThreshold(), vo.getThreeHourThreshold()));
        // 转换3小时阈值
        configs.add(createConfig(vo, WarnType.Type.RAIN_OVER_3H,3, vo.getThreeHourThreshold(), vo.getSixHourThreshold()));
        // 转换6小时阈值
        configs.add(createConfig(vo, WarnType.Type.RAIN_OVER_6H,6, vo.getSixHourThreshold(), WarnType.MAX_THRESHOLD));
        return configs;
    }
    
    private ConfigWarnDTO createConfig(RainfallThresholdVO vo, WarnType.Type warnType, Integer duration, Double minThreshold, Double maxThreshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnName(warnType.getDesc());
        config.setWarnType(warnType.getCode());
        config.setDuration(duration);
        // 空阈值不写 max，避免未配置被当成有值；双空由 updateAll 删除旧配置
        if (minThreshold != null) {
            config.setThresholdMin(new BigDecimal(minThreshold));
            if (maxThreshold != null) {
                config.setThresholdMax(new BigDecimal(maxThreshold));
            }
        }
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }


    // 多个后端实体 → 前端VO
    public List<RainfallThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        // 按stationCode分组
        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        // 转换为前端VO列表
        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    RainfallThresholdVO vo = new RainfallThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());
                    // 设置各时段阈值
                    stationConfigs.forEach(config -> {
                        switch (config.getDuration()) {
                            case 1:
                                vo.setOneHourThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case 3:
                                vo.setThreeHourThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case 6:
                                vo.setSixHourThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            default:
                        }
                    });

                    return vo;
                })
                .collect(Collectors.toList());
    }
}