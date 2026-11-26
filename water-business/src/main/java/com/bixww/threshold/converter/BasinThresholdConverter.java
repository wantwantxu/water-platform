package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.BasinThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.utils.SparkSafeConvertUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BasinThresholdConverter {

    public List<ConfigWarnDTO> convertToEntities(BasinThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        configs.add(createConfig(vo, 3, vo.getThreeHourThreshold(), vo.getSixHourThreshold()));
        configs.add(createConfig(vo, 6, vo.getSixHourThreshold(), vo.getTwelveHourThreshold()));
        configs.add(createConfig(vo, 12, vo.getTwelveHourThreshold(), WarnType.MAX_THRESHOLD));
        return configs;
    }

    private ConfigWarnDTO createConfig(BasinThresholdVO vo, int duration, Double minThreshold, Double maxThreshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnName(WarnType.Type.BASIN_RAIN.getDesc());
        config.setWarnType(WarnType.Type.BASIN_RAIN.getCode());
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

    public List<BasinThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ConfigWarnDTO>> groupedByBasin = entities.stream()
                .filter(cfg -> WarnType.Type.BASIN_RAIN.getCode().equals(cfg.getWarnType()))
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd, LinkedHashMap::new, Collectors.toList()));

        return groupedByBasin.values().stream()
                .map(basinConfigs -> {
                    ConfigWarnDTO first = basinConfigs.get(0);
                    BasinThresholdVO vo = new BasinThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());
                    basinConfigs.forEach(config -> {
                        if (config.getDuration() == null) {
                            return;
                        }
                        switch (config.getDuration()) {
                            case 3:
                                vo.setThreeHourThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case 6:
                                vo.setSixHourThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case 12:
                                vo.setTwelveHourThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            default:
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
