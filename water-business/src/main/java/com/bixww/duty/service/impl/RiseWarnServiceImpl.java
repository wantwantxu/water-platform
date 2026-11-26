package com.bixww.duty.service.impl;

import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.mapper.WarnDetectMapper;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.duty.service.WarnBaseService;
import com.bixww.xcommon.constants.HandleStatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 涨幅预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 */
@Component
public class RiseWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(RiseWarnServiceImpl.class);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行涨幅预警检查...");

            // 1. 获取涨幅报警配置
            List<String> warnCodes = new ArrayList<>();
            warnCodes.addAll(WarnType.getBusinessCodes(WarnType.Type.WATER_RISES));
            warnCodes.addAll(WarnType.getBusinessCodes(WarnType.Type.FLOW_RISES));

            List<SsConfigWarn> configList = ssConfigWarnService.list(warnCodes);
            if (configList.isEmpty()) {
                logger.warn("未找到涨幅报警配置，终止执行");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条涨幅报警配置", configList.size());

            // 2. 分别计算水位和流量的涨幅
            List<SsWarnLog> warnList = new ArrayList<>();

            // 水位涨幅
            warnList.addAll(checkRises(configList, "z", Arrays.asList("1h", "3h", "12h")));
            // 流量涨幅
            warnList.addAll(checkRises(configList, "q", Arrays.asList("1h", "3h", "12h")));

            return warnList;

        } catch (Exception e) {
            logger.error("涨幅预警检查发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("涨幅预警检查执行结束");
        }
    }

    private List<SsWarnLog> checkRises(List<SsConfigWarn> configList, String field, List<String> windows) {
        List<SsWarnLog> warnings = new ArrayList<>();
        String typePrefix = "z".equals(field) ? "WATER_RISE" : "FLOW_RISE";

        for (String window : windows) {
            try {
                int seconds = getWindowSeconds(window);
                int durationHours = seconds / 3600;

                // 计算该窗口内各站点涨幅
                LocalDateTime since = LocalDateTime.now().minusSeconds(seconds);
                List<Map<String, Object>> riseData = warnDetectMapper.calcRiseValues(field, since);
                if (riseData.isEmpty()) {
                    continue;
                }

                // 构建涨幅映射
                Map<String, Map<String, Object>> riseByStcd = riseData.stream()
                        .collect(Collectors.toMap(
                                row -> (String) row.get("stcd"),
                                row -> row,
                                (a, b) -> a));

                // 匹配配置中的涨幅类型
                String warnTypeKey = typePrefix + "_" + window.toUpperCase();
                WarnType.Type type = null;
                try {
                    type = WarnType.Type.valueOf(warnTypeKey);
                } catch (IllegalArgumentException e) {
                    logger.warn("未知预警类型: {}", warnTypeKey);
                    continue;
                }

                String warnTypeCode = type.getCode();
                List<SsConfigWarn> matchedConfigs = configList.stream()
                        .filter(cfg -> warnTypeCode.equals(cfg.getWarnType()))
                        .collect(Collectors.toList());

                for (SsConfigWarn cfg : matchedConfigs) {
                    Map<String, Object> data = riseByStcd.get(cfg.getStcd());
                    if (data == null) continue;

                    BigDecimal riseValue = toBigDecimal(data.get("rise_value"));
                    if (riseValue == null || cfg.getThresholdMin() == null) continue;

                    // 涨幅在阈值范围内
                    if (riseValue.compareTo(cfg.getThresholdMin()) > 0 &&
                            (cfg.getThresholdMax() == null || riseValue.compareTo(cfg.getThresholdMax()) < 0)) {

                        SsWarnLog warn = new SsWarnLog();
                        warn.setStcd(cfg.getStcd());
                        warn.setStnm(cfg.getStnm());
                        warn.setTriggerValue(riseValue);
                        warn.setTm(toLocalDateTime(data.get("tm")));
                        warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setDuration(durationHours);
                        warn.setWarnLevel(0);
                        warn.setThresholdValue(cfg.getThresholdMin());
                        warn.setWarnType(warnTypeCode);

                        warnings.add(warn);
                        logger.info("生成报警记录 - 站号: {}, 类型: {}, 涨幅: {}",
                                cfg.getStcd(), warnTypeCode, riseValue);
                    }
                }

                logger.debug("窗口[{}]涨幅数据量: {}", window, riseData.size());

            } catch (Exception e) {
                logger.error("窗口[{}]涨幅计算异常", window, e);
            }
        }

        return warnings;
    }

    private int getWindowSeconds(String window) {
        switch (window) {
            case "1h": return 3600;
            case "3h": return 10800;
            case "12h": return 43200;
            default:
                throw new IllegalArgumentException("无效时间窗口: " + window);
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
