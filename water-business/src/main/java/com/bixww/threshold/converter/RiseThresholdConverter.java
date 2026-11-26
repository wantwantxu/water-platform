package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.RiseThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.utils.SparkSafeConvertUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RiseThresholdConverter {

    /**
     * 将前端VO转换为多个后端实体
     */
    public List<ConfigWarnDTO> convertToEntities(RiseThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();

        // 水位涨幅配置
        configs.add(createConfig(vo, WarnType.Type.WATER_RISE_1H, 1, vo.getWaterOneHourRise(), vo.getWaterThreeHourRise()));
        configs.add(createConfig(vo, WarnType.Type.WATER_RISE_3H, 3, vo.getWaterThreeHourRise(), vo.getWaterTwelveHourRise()));
        configs.add(createConfig(vo, WarnType.Type.WATER_RISE_12H, 12, vo.getWaterTwelveHourRise(), WarnType.MAX_THRESHOLD));

        // 流量涨幅配置
        configs.add(createConfig(vo, WarnType.Type.FLOW_RISE_1H, 1, vo.getFlowOneHourRise(), vo.getFlowThreeHourRise()));
        configs.add(createConfig(vo, WarnType.Type.FLOW_RISE_3H, 3, vo.getFlowThreeHourRise(), vo.getFlowTwelveHourRise()));
        configs.add(createConfig(vo, WarnType.Type.FLOW_RISE_12H, 12, vo.getFlowTwelveHourRise(), WarnType.MAX_THRESHOLD));
        return configs;
    }

    private ConfigWarnDTO createConfig(RiseThresholdVO vo, WarnType.Type warnType,
                                       Integer duration, Double minThreshold, Double maxThreshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType.getCode());
        config.setWarnName(warnType.getDesc());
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

    /**
            * 将多个后端实体转换为前端VO
     */
    public List<RiseThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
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
                    RiseThresholdVO vo = new RiseThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());

                    stationConfigs.forEach(config -> {
                        String warnType = config.getWarnType();
                        WarnType.Type type = WarnType.Type.valueOf(warnType.toUpperCase());
                        switch (type) {
                            // 水位涨幅
                            case WATER_RISE_1H:
                                vo.setWaterOneHourRise(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case WATER_RISE_3H:
                                vo.setWaterThreeHourRise(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case WATER_RISE_12H:
                                vo.setWaterTwelveHourRise(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;

                            // 流量涨幅
                            case FLOW_RISE_1H:
                                vo.setFlowOneHourRise(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case FLOW_RISE_3H:
                                vo.setFlowThreeHourRise(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                            case FLOW_RISE_12H:
                                vo.setFlowTwelveHourRise(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
                                break;
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }
}