package com.bixww.threshold.converter;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.vo.MissingThresholdVO;
import com.bixww.duty.config.WarnType;
import com.bixww.xcommon.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 缺报配置转换。
 * <ul>
 *   <li>段制缺报：duration = 段制数</li>
 *   <li>连续缺报：thresholdMin = 1小时连续缺报次数，thresholdMax = 整点连续缺报次数</li>
 *   <li>平安报：duration = 1 或 2</li>
 * </ul>
 */
public class MissingThresholdConverter {

    private static final Set<Integer> SECTION_PERIODS =
            new HashSet<>(Arrays.asList(1, 2, 4, 8, 12, 24));
    private static final Set<Integer> HEARTBEAT_PERIODS =
            new HashSet<>(Arrays.asList(1, 2));

    public List<ConfigWarnDTO> convertToEntities(MissingThresholdVO vo) {
        List<ConfigWarnDTO> configs = new ArrayList<>();
        String warnType = resolveWarnType(vo);
        if (!StringUtils.isNotBlank(warnType)) {
            return configs;
        }

        if (WarnType.Type.PERIODIC_MISSING.getCode().equals(warnType)) {
            Integer period = vo.getSectionPeriod();
            if (period != null && SECTION_PERIODS.contains(period)) {
                configs.add(createPeriodic(vo, period));
            }
            return configs;
        }

        if (WarnType.Type.CONTINUOUS_MISSING.getCode().equals(warnType)) {
            if (vo.getHourlyContinuousCount() != null || vo.getOnHourContinuousCount() != null) {
                configs.add(createContinuous(vo));
            }
            return configs;
        }

        if (WarnType.Type.HEARTBEAT_MISSING.getCode().equals(warnType)) {
            Integer period = vo.getHeartbeatPeriod();
            if (period != null && HEARTBEAT_PERIODS.contains(period)) {
                configs.add(createHeartbeat(vo, period));
            }
            return configs;
        }

        return configs;
    }

    private String resolveWarnType(MissingThresholdVO vo) {
        if (StringUtils.isNotBlank(vo.getWarnType())) {
            return vo.getWarnType();
        }
        if (vo.getSectionPeriod() != null) {
            return WarnType.Type.PERIODIC_MISSING.getCode();
        }
        if (vo.getHourlyContinuousCount() != null || vo.getOnHourContinuousCount() != null) {
            return WarnType.Type.CONTINUOUS_MISSING.getCode();
        }
        if (vo.getHeartbeatPeriod() != null) {
            return WarnType.Type.HEARTBEAT_MISSING.getCode();
        }
        return null;
    }

    private ConfigWarnDTO createPeriodic(MissingThresholdVO vo, int period) {
        ConfigWarnDTO config = base(vo, WarnType.Type.PERIODIC_MISSING);
        config.setDuration(period);
        config.setThresholdMin(null);
        config.setThresholdMax(null);
        return config;
    }

    private ConfigWarnDTO createContinuous(MissingThresholdVO vo) {
        ConfigWarnDTO config = base(vo, WarnType.Type.CONTINUOUS_MISSING);
        config.setDuration(0);
        if (vo.getHourlyContinuousCount() != null) {
            config.setThresholdMin(BigDecimal.valueOf(vo.getHourlyContinuousCount()));
        }
        if (vo.getOnHourContinuousCount() != null) {
            config.setThresholdMax(BigDecimal.valueOf(vo.getOnHourContinuousCount()));
        }
        return config;
    }

    private ConfigWarnDTO createHeartbeat(MissingThresholdVO vo, int period) {
        ConfigWarnDTO config = base(vo, WarnType.Type.HEARTBEAT_MISSING);
        config.setDuration(period);
        config.setThresholdMin(null);
        config.setThresholdMax(null);
        return config;
    }

    private ConfigWarnDTO base(MissingThresholdVO vo, WarnType.Type type) {
        ConfigWarnDTO config = new ConfigWarnDTO();
        config.setWarnType(type.getCode());
        config.setWarnName(type.getDesc());
        config.setStcd(vo.getStcd());
        config.setStnm(vo.getStnm());
        config.setNotifyRuleId(vo.getNotifyRuleId());
        config.setNotifyRuleName(vo.getNotifyRuleName());
        return config;
    }

    public List<MissingThresholdVO> convertToFrontVO(List<ConfigWarnDTO> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<ConfigWarnDTO>> grouped = entities.stream()
                .collect(Collectors.groupingBy(cfg -> cfg.getStcd() + "|" + cfg.getWarnType()));

        return grouped.values().stream()
                .map(stationConfigs -> {
                    ConfigWarnDTO first = stationConfigs.get(0);
                    MissingThresholdVO vo = new MissingThresholdVO();
                    vo.setStcd(first.getStcd());
                    vo.setStnm(first.getStnm());
                    vo.setNotifyRuleId(first.getNotifyRuleId());
                    vo.setNotifyRuleName(first.getNotifyRuleName());
                    vo.setStatus(first.getStatus());
                    vo.setWarnType(first.getWarnType());

                    for (ConfigWarnDTO config : stationConfigs) {
                        String code = config.getWarnType();
                        if (WarnType.Type.PERIODIC_MISSING.getCode().equals(code)) {
                            vo.setSectionPeriod(config.getDuration());
                        } else if (WarnType.Type.CONTINUOUS_MISSING.getCode().equals(code)) {
                            if (config.getThresholdMin() != null) {
                                vo.setHourlyContinuousCount(config.getThresholdMin().intValue());
                            }
                            if (config.getThresholdMax() != null) {
                                vo.setOnHourContinuousCount(config.getThresholdMax().intValue());
                            }
                        } else if (WarnType.Type.HEARTBEAT_MISSING.getCode().equals(code)) {
                            vo.setHeartbeatPeriod(config.getDuration());
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
