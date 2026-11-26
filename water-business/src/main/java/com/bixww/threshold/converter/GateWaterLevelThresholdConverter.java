package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.GateWaterLevelThresholdVO;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GateWaterLevelThresholdConverter {

    public static final String STATION_TYPE_GATE = "gate";
    public static final String STATION_TYPE_CANAL = "canal";

    public List<ConfigWarnDTO> convertToEntities(GateWaterLevelThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        String stationType = normalizeStationType(vo);
        if (STATION_TYPE_CANAL.equals(stationType)) {
            // 渠道旁水位站：仅单水位，超阈值（＞）报警
            configs.add(createConfig(vo, WarnTypeEnum.Type.WATER_OVER, vo.getWaterLevelThreshold(), WarnTypeEnum.MAX_THRESHOLD));
            return configs;
        }
        // 闸门站：闸前 / 闸后，超阈值（＞）报警；未填的侧不生成配置
        if (vo.getGateWaterLevelFrontThreshold() != null) {
            configs.add(createConfig(vo, WarnTypeEnum.Type.GATE_WATER_LEVEL_FRONT_OVER_THRESHOLD,
                    vo.getGateWaterLevelFrontThreshold(), WarnTypeEnum.MAX_THRESHOLD));
        }
        if (vo.getGateWaterLevelBackThreshold() != null) {
            configs.add(createConfig(vo, WarnTypeEnum.Type.GATE_WATER_LEVEL_BACK_OVER_THRESHOLD,
                    vo.getGateWaterLevelBackThreshold(), WarnTypeEnum.MAX_THRESHOLD));
        }
        return configs;
    }

    private String normalizeStationType(GateWaterLevelThresholdVO vo) {
        if (vo != null && StringUtils.isNotBlank(vo.getStationType())) {
            String t = vo.getStationType().trim().toLowerCase();
            if (STATION_TYPE_CANAL.equals(t) || STATION_TYPE_GATE.equals(t)) {
                return t;
            }
        }
        // 兼容旧数据：有渠道水位字段则视为渠道站
        if (vo != null && vo.getWaterLevelThreshold() != null
                && vo.getGateWaterLevelFrontThreshold() == null
                && vo.getGateWaterLevelBackThreshold() == null) {
            return STATION_TYPE_CANAL;
        }
        return STATION_TYPE_GATE;
    }

    private ConfigWarnDTO createConfig(GateWaterLevelThresholdVO vo, WarnTypeEnum.Type warnType,
                                       Double threshold, Double maxThreshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType.getCode());
        config.setWarnName(warnType.getDesc());
        config.setDuration(0);
        // 超水位报警：阈值写入 thresholdMin；未配置时不写 max，便于空删
        if (threshold != null) {
            config.setThresholdMin(BigDecimal.valueOf(threshold));
            if (maxThreshold != null) {
                config.setThresholdMax(BigDecimal.valueOf(maxThreshold));
            }
        }
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }

    public List<GateWaterLevelThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    GateWaterLevelThresholdVO vo = new GateWaterLevelThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());
                    vo.setStationType(STATION_TYPE_GATE);

                    stationConfigs.forEach(config -> {
                        String warnType = config.getWarnType();
                        if (WarnTypeEnum.Type.WATER_OVER.getCode().equals(warnType)) {
                            vo.setStationType(STATION_TYPE_CANAL);
                            vo.setWaterLevelThreshold(safeGetDouble(config.getThresholdMin()));
                        } else if (WarnTypeEnum.Type.GATE_WATER_LEVEL_FRONT_OVER_THRESHOLD.getCode().equals(warnType)) {
                            vo.setStationType(STATION_TYPE_GATE);
                            vo.setGateWaterLevelFrontThreshold(safeGetDouble(config.getThresholdMin()));
                        } else if (WarnTypeEnum.Type.GATE_WATER_LEVEL_BACK_OVER_THRESHOLD.getCode().equals(warnType)) {
                            vo.setStationType(STATION_TYPE_GATE);
                            vo.setGateWaterLevelBackThreshold(safeGetDouble(config.getThresholdMin()));
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }

    public static Double safeGetDouble(BigDecimal v) {
        if (v == null) {
            return null;
        }
        return v.doubleValue();
    }
}
