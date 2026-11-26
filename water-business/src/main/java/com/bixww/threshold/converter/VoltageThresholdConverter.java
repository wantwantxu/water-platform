package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.VoltageThresholdVO;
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
 * 低电压阈值转换。
 * <p>
 * 约定：偏低类报警阈值存 {@code thresholdMax}，检测判定 {@code voltage < thresholdMax}。
 * </p>
 */
public class VoltageThresholdConverter {

    public List<ConfigWarnDTO> convertToEntities(VoltageThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        configs.add(createLowVoltageConfig(vo));
        return configs;
    }

    private ConfigWarnDTO createLowVoltageConfig(VoltageThresholdVO vo) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setWarnType(WarnType.Type.LOW_VOLTAGE.getCode());
        config.setWarnName(WarnType.Type.LOW_VOLTAGE.getDesc());
        config.setDuration(0);
        // 偏低：阈值只写 thresholdMax；清空 thresholdMin，避免与旧数据/错误占位混淆
        config.setThresholdMin(null);
        if (vo.getVoltageThreshold() != null) {
            config.setThresholdMax(BigDecimal.valueOf(vo.getVoltageThreshold()));
        }
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }

    public List<VoltageThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ConfigWarnDTO>> groupedByStation = entities.stream()
                .collect(Collectors.groupingBy(ConfigWarnDTO::getStcd));

        return groupedByStation.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    VoltageThresholdVO vo = new VoltageThresholdVO();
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
                        if (type == WarnType.Type.LOW_VOLTAGE) {
                            vo.setVoltageThreshold(SparkSafeConvertUtil.safeGetDouble(
                                    ThresholdFields.resolveUnderLimit(
                                            config.getThresholdMin(), config.getThresholdMax())));
                        }
                    });
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
