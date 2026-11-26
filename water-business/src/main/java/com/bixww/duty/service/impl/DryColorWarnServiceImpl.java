package com.bixww.duty.service.impl;

import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.duty.config.ThresholdFields;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.mapper.WarnDetectMapper;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.duty.service.WarnBaseService;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 枯水预警检测服务（偏枯 / 黄 / 橙 / 红，水位 + 流量）。
 * <p>
 * 与洪水超阈值方向相反：枯水是「水位/流量低于阈值」。
 * 阈值关系 red &lt; orange &lt; yellow &lt; dry（偏枯）（阈值越小越严重），
 * 检测从最严重的红色开始判断。
 * </p>
 * <p>
 * 偏低约定：阈值存 {@code threshold_max}，判定 {@code value ≤ threshold_max}。
 * </p>
 */
@Component
public class DryColorWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(DryColorWarnServiceImpl.class);

    private static final List<String> DRY_COLOR_TYPES = WarnType.getBusinessCodes(WarnType.Type.ALL_DRY_COLORS);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行枯水预警检查（水位/流量各偏枯黄橙红）...");

            List<SsConfigWarn> configList = ssConfigWarnService.list(DRY_COLOR_TYPES);
            if (configList.isEmpty()) {
                logger.warn("未找到枯水预警配置，终止执行");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条枯水预警配置", configList.size());

            // stcd -> warnType -> 偏低阈值（thresholdMax）
            Map<String, Map<String, BigDecimal>> thresholdMatrix = new HashMap<>();
            Map<String, String> stationNames = new HashMap<>();
            for (SsConfigWarn cfg : configList) {
                BigDecimal under = ThresholdFields.resolveUnderLimit(cfg);
                if (under == null) {
                    continue;
                }
                thresholdMatrix.computeIfAbsent(cfg.getStcd(), k -> new HashMap<>())
                        .put(cfg.getWarnType(), under);
                stationNames.put(cfg.getStcd(), cfg.getStnm());
            }

            LocalDateTime since = LocalDateTime.now().minusMinutes(15);
            List<Map<String, Object>> realtimeData = warnDetectMapper.findLatestRiverData(since);
            if (realtimeData.isEmpty()) {
                logger.warn("未获取到实时数据");
                return Collections.emptyList();
            }

            List<SsWarnLog> warnList = new ArrayList<>();
            for (Map<String, Object> data : realtimeData) {
                String stcd = (String) data.get("stcd");
                BigDecimal z = toBigDecimal(data.get("z"));
                BigDecimal q = toBigDecimal(data.get("q"));
                LocalDateTime tm = toLocalDateTime(data.get("tm"));

                Map<String, BigDecimal> thresholds = thresholdMatrix.get(stcd);
                if (thresholds == null) {
                    continue;
                }

                String waterDryLevel = determineDryLevel(z, thresholds,
                        "water_dry_red", "water_dry_orange", "water_dry_yellow", "water_dry");
                String flowDryLevel = determineDryLevel(q, thresholds,
                        "flow_dry_red", "flow_dry_orange", "flow_dry_yellow", "flow_dry");

                String finalLevel;
                if (!"normal".equals(waterDryLevel)) {
                    finalLevel = waterDryLevel;
                } else if (!"normal".equals(flowDryLevel)) {
                    finalLevel = flowDryLevel;
                } else {
                    continue;
                }

                BigDecimal threshold = thresholds.get(finalLevel);
                boolean isWater = StringUtils.contains(finalLevel, "water");

                SsWarnLog warn = new SsWarnLog();
                warn.setStcd(stcd);
                warn.setStnm(stationNames.get(stcd));
                warn.setTm(tm);
                warn.setTriggerTime(LocalDateTime.now());
                warn.setWarnType(finalLevel);
                warn.setThresholdValue(threshold);
                String[] parts = finalLevel.split("_");
                warn.setWarnLevel(getLevelValue(parts[parts.length - 1]));

                BigDecimal value = isWater ? z : q;
                warn.setTriggerValue(value);
                warn.setRtValue(value);
                warn.setSendStatus("0");
                warn.setDuration(0);
                warn.setHandleStatus("pending");

                warnList.add(warn);
                logger.info("生成枯水报警记录 - 站号: {}, 级别: {}", stcd, finalLevel);
            }

            return warnList;

        } catch (Exception e) {
            logger.error("枯水颜色预警检查发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("枯水颜色预警检查执行结束");
        }
    }

    /**
     * 枯水：值越低越严重。偏低阈值存 thresholdMax，判定 value ≤ max。
     * 顺序：红 → 橙 → 黄 → 偏枯。
     */
    private String determineDryLevel(BigDecimal value, Map<String, BigDecimal> thresholds,
                                     String redKey, String orangeKey, String yellowKey, String mildKey) {
        if (value == null) {
            return "normal";
        }

        BigDecimal redMax = thresholds.get(redKey);
        BigDecimal orangeMax = thresholds.get(orangeKey);
        BigDecimal yellowMax = thresholds.get(yellowKey);
        BigDecimal mildMax = thresholds.get(mildKey);

        if (redMax != null && value.compareTo(redMax) <= 0) {
            return redKey;
        }
        if (orangeMax != null && value.compareTo(orangeMax) <= 0) {
            return orangeKey;
        }
        if (yellowMax != null && value.compareTo(yellowMax) <= 0) {
            return yellowKey;
        }
        if (mildMax != null && value.compareTo(mildMax) <= 0) {
            return mildKey;
        }

        return "normal";
    }

    private int getLevelValue(String color) {
        switch (color.toUpperCase()) {
            case "RED":
                return 1;
            case "ORANGE":
                return 2;
            case "YELLOW":
                return 3;
            case "DRY":
                return 4;
            default:
                return 5;
        }
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(value.toString());
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }
        if (value instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) value).toLocalDateTime();
        }
        return null;
    }
}
