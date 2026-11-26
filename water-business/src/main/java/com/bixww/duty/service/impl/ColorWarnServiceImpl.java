package com.bixww.duty.service.impl;

import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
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
import java.util.stream.Collectors;

/**
 * 四色预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame PIVOT 操作
 */
@Component
public class ColorWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(ColorWarnServiceImpl.class);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行水位流量四色预警检查...");

            // 1. 获取四色预警阈值配置
            List<SsConfigWarn> configList = ssConfigWarnService.list(WarnType.getBusinessCodes(WarnType.Type.ALL_COLORS));
            if (configList.isEmpty()) {
                logger.warn("未找到四色预警配置，终止执行");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条四色预警配置", configList.size());

            // 2. 构建阈值矩阵：stcd -> warnType -> thresholdMin
            Map<String, Map<String, BigDecimal>> thresholdMatrix = new HashMap<>();
            Map<String, String> stationNames = new HashMap<>();
            for (SsConfigWarn cfg : configList) {
                thresholdMatrix.computeIfAbsent(cfg.getStcd(), k -> new HashMap<>())
                        .put(cfg.getWarnType(), cfg.getThresholdMin());
                stationNames.put(cfg.getStcd(), cfg.getStnm());
            }

            // 3. 读取实时数据（最近1小时）
            LocalDateTime since = LocalDateTime.now().minusHours(1);
            List<Map<String, Object>> realtimeData = warnDetectMapper.findRecentRiverData(since);
            if (realtimeData.isEmpty()) {
                logger.warn("未获取到实时数据");
                return Collections.emptyList();
            }
            logger.info("实时数据量: {}", realtimeData.size());

            // 4. 逐站计算预警等级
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

                // 水位四色判断
                String waterLevelColor = determineColorLevel(z, thresholds,
                        "water_red", "water_orange", "water_yellow", "water_blue");

                // 流量四色判断
                String flowColor = determineColorLevel(q, thresholds,
                        "flow_red", "flow_orange", "flow_yellow", "flow_blue");

                // 取最高级别
                String finalAlertLevel;
                if (!"normal".equals(waterLevelColor)) {
                    finalAlertLevel = waterLevelColor;
                } else if (!"normal".equals(flowColor)) {
                    finalAlertLevel = flowColor;
                } else {
                    continue; // 两者都正常
                }

                // 获取阈值
                BigDecimal thresholdMin = thresholds.get(finalAlertLevel);

                // 构建告警记录
                SsWarnLog warn = new SsWarnLog();
                warn.setStcd(stcd);
                warn.setStnm(stationNames.get(stcd));
                warn.setTm(tm);
                warn.setTriggerTime(LocalDateTime.now());
                warn.setWarnType(finalAlertLevel);
                warn.setThresholdValue(thresholdMin);
                warn.setWarnLevel(getLevelValue(finalAlertLevel.split("_")[1]));

                if (StringUtils.contains(finalAlertLevel, "water")) {
                    warn.setTriggerValue(z);
                    warn.setRtValue(z);
                } else {
                    warn.setTriggerValue(q);
                    warn.setRtValue(q);
                }

                warn.setSendStatus("0");
                warn.setDuration(0);
                warn.setHandleStatus("pending");

                warnList.add(warn);
                logger.info("生成报警记录 - 站号: {}, 级别: {}", stcd, finalAlertLevel);
            }

            return warnList;

        } catch (Exception e) {
            logger.error("四色预警检查发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("四色预警检查执行结束");
        }
    }

    /**
     * 判断四色预警等级
     */
    private String determineColorLevel(BigDecimal value, Map<String, BigDecimal> thresholds,
                                        String redKey, String orangeKey, String yellowKey, String blueKey) {
        if (value == null) return "normal";

        BigDecimal redMin = thresholds.get(redKey);
        BigDecimal orangeMin = thresholds.get(orangeKey);
        BigDecimal yellowMin = thresholds.get(yellowKey);
        BigDecimal blueMin = thresholds.get(blueKey);

        if (redMin != null && value.compareTo(redMin) >= 0) return redKey;
        if (orangeMin != null && value.compareTo(orangeMin) >= 0) return orangeKey;
        if (yellowMin != null && value.compareTo(yellowMin) >= 0) return yellowKey;
        if (blueMin != null && value.compareTo(blueMin) >= 0) return blueKey;

        return "normal";
    }

    private int getLevelValue(String color) {
        switch (color.toUpperCase()) {
            case "RED": return 1;
            case "ORANGE": return 2;
            case "YELLOW": return 3;
            case "BLUE": return 4;
            default: return 4;
        }
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        return new BigDecimal(value.toString());
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDateTime) return (LocalDateTime) value;
        if (value instanceof java.sql.Timestamp) return ((java.sql.Timestamp) value).toLocalDateTime();
        return null;
    }
}
