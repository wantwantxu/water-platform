package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.PowerStationConfigBaseVO;
import com.bixww.threshold.vo.PowerStationFlowDownThresholdVO;
import com.bixww.threshold.vo.PowerStationFlowOverThresholdVO;
import com.bixww.threshold.vo.PowerStationFlowUpThresholdVO;
import com.bixww.threshold.vo.PowerStationWaterOverThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.utils.SparkSafeConvertUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 电站四类报警阈值转换（涨幅 / 降幅 / 水位超限 / 流量超限）。
 */
public final class PowerStationThresholdConverter {

    private PowerStationThresholdConverter() {
    }

    public static ConfigWarnDTO toEntity(PowerStationFlowUpThresholdVO vo) {
        return createConfig(vo, WarnType.Type.POWERSTATION_FLOW_UP, 1, vo.getFlowUpThreshold(), null);
    }

    public static ConfigWarnDTO toEntity(PowerStationFlowDownThresholdVO vo) {
        return createConfig(vo, WarnType.Type.POWERSTATION_FLOW_DOWN, 1, vo.getFlowDownThreshold(), null);
    }

    public static ConfigWarnDTO toEntity(PowerStationFlowOverThresholdVO vo) {
        return createConfig(vo, WarnType.Type.POWERSTATION_FLOW_OVER, 3, vo.getFlowThreshold(), null);
    }

    public static ConfigWarnDTO toEntity(PowerStationWaterOverThresholdVO vo) {
        return createConfig(vo, WarnType.Type.POWERSTATION_WATER_OVER, 12,
                vo.getWaterLevelThreshold(), vo.getNormalStorageLevel());
    }

    public static List<PowerStationFlowUpThresholdVO> toFlowUpFrontList(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<PowerStationFlowUpThresholdVO> result = new ArrayList<>();
        for (ConfigWarnDTO config : entities) {
            if (!isType(config, WarnType.Type.POWERSTATION_FLOW_UP)
                    && !"powerStation_flow_change".equals(config.getWarnType())) {
                continue;
            }
            PowerStationFlowUpThresholdVO vo = new PowerStationFlowUpThresholdVO();
            fillBase(vo, config);
            vo.setFlowUpThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
            result.add(vo);
        }
        return result;
    }

    public static List<PowerStationFlowDownThresholdVO> toFlowDownFrontList(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<PowerStationFlowDownThresholdVO> result = new ArrayList<>();
        for (ConfigWarnDTO config : entities) {
            if (!isType(config, WarnType.Type.POWERSTATION_FLOW_DOWN)
                    && !"powerStation_flow_drop".equals(config.getWarnType())) {
                continue;
            }
            PowerStationFlowDownThresholdVO vo = new PowerStationFlowDownThresholdVO();
            fillBase(vo, config);
            vo.setFlowDownThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
            result.add(vo);
        }
        return result;
    }

    public static List<PowerStationFlowOverThresholdVO> toFlowOverFrontList(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<PowerStationFlowOverThresholdVO> result = new ArrayList<>();
        for (ConfigWarnDTO config : entities) {
            if (!isType(config, WarnType.Type.POWERSTATION_FLOW_OVER)) {
                continue;
            }
            PowerStationFlowOverThresholdVO vo = new PowerStationFlowOverThresholdVO();
            fillBase(vo, config);
            vo.setFlowThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
            result.add(vo);
        }
        return result;
    }

    public static List<PowerStationWaterOverThresholdVO> toWaterOverFrontList(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<PowerStationWaterOverThresholdVO> result = new ArrayList<>();
        for (ConfigWarnDTO config : entities) {
            if (!isType(config, WarnType.Type.POWERSTATION_WATER_OVER)) {
                continue;
            }
            PowerStationWaterOverThresholdVO vo = new PowerStationWaterOverThresholdVO();
            fillBase(vo, config);
            vo.setWaterLevelThreshold(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMin()));
            vo.setNormalStorageLevel(SparkSafeConvertUtil.safeGetDouble(config.getThresholdMax()));
            result.add(vo);
        }
        return result;
    }

    private static boolean isType(ConfigWarnDTO config, WarnType.Type type) {
        return config != null && type.getCode().equals(config.getWarnType());
    }

    private static void fillBase(PowerStationConfigBaseVO vo, ConfigWarnDTO config) {
        vo.setStcd(config.getStcd());
        vo.setStnm(config.getStnm());
        vo.setNotifyRuleId(config.getNotifyRuleId());
        vo.setNotifyRuleName(config.getNotifyRuleName());
        vo.setStatus(config.getStatus());
    }

    private static ConfigWarnDTO createConfig(PowerStationConfigBaseVO vo, WarnType.Type warnType,
                                              Integer duration, Double minThreshold, Double maxThreshold) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(warnType.getCode());
        config.setWarnName(warnType.getDesc());
        config.setDuration(duration);
        if (minThreshold != null) {
            config.setThresholdMin(BigDecimal.valueOf(minThreshold));
        }
        if (maxThreshold != null) {
            config.setThresholdMax(BigDecimal.valueOf(maxThreshold));
        }
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }
}
