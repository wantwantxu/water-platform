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
 * 降雨预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 */
@Component
public class RainfallWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(RainfallWarnServiceImpl.class);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行降雨预警检查...");

            // 1. 获取雨量报警配置
            List<SsConfigWarn> configList = ssConfigWarnService.list(WarnType.getBusinessCodes(WarnType.Type.ALL_RAIN));
            if (configList.isEmpty()) {
                logger.warn("未找到任何雨量报警配置，终止执行");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条雨量报警配置", configList.size());

            // 2. 计算1小时、3小时、6小时累计降雨量
            List<SsWarnLog> warnList = new ArrayList<>();

            // 1小时窗口
            warnList.addAll(checkWindowRainfall(configList, 3600, WarnType.Type.RAIN_OVER_1H, "1h", 1));
            // 3小时窗口
            warnList.addAll(checkWindowRainfall(configList, 10800, WarnType.Type.RAIN_OVER_3H, "3h", 3));
            // 6小时窗口
            warnList.addAll(checkWindowRainfall(configList, 21600, WarnType.Type.RAIN_OVER_6H, "6h", 6));

            return warnList;

        } catch (Exception e) {
            logger.error("降雨预警检查发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("降雨预警检查执行结束");
        }
    }

    private List<SsWarnLog> checkWindowRainfall(List<SsConfigWarn> configList, int windowSeconds,
                                                 WarnType.Type warnType, String windowName, int durationHours) {
        try {
            // 获取该预警类型的配置（无配置则跳过，避免无用窗口白跑）
            String warnTypeCode = warnType.getCode();
            List<SsConfigWarn> matchedConfigs = configList.stream()
                    .filter(cfg -> warnTypeCode.equals(cfg.getWarnType()))
                    .filter(cfg -> cfg.getStcd() != null && cfg.getThresholdMin() != null)
                    .collect(Collectors.toList());
            if (matchedConfigs.isEmpty()) {
                return Collections.emptyList();
            }

            List<String> stcds = matchedConfigs.stream()
                    .map(SsConfigWarn::getStcd)
                    .distinct()
                    .collect(Collectors.toList());

            // 仅查配置站点累计降雨量，避免全站时间窗聚合超时
            LocalDateTime since = LocalDateTime.now().minusSeconds(windowSeconds);
            List<Map<String, Object>> rainfallData = warnDetectMapper.calcWindowRainfall(since, stcds);
            if (rainfallData.isEmpty()) {
                return Collections.emptyList();
            }

            // 按站点分组构建降雨量映射
            Map<String, Map<String, Object>> rainfallByStcd = rainfallData.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("stcd"),
                            row -> row,
                            (a, b) -> a));

            List<SsWarnLog> warnings = new ArrayList<>();
            for (SsConfigWarn cfg : matchedConfigs) {
                Map<String, Object> data = rainfallByStcd.get(cfg.getStcd());
                if (data == null) {
                    continue;
                }

                BigDecimal rainfall = toBigDecimal(data.get("rainfall"));
                BigDecimal thresholdMin = cfg.getThresholdMin();
                if (thresholdMin != null && rainfall != null && rainfall.compareTo(thresholdMin) >= 0) {
                    SsWarnLog warn = new SsWarnLog();
                    warn.setStcd(cfg.getStcd());
                    warn.setStnm(cfg.getStnm());
                    warn.setAddvcd(cfg.getAddvcd());
                    warn.setTriggerValue(rainfall);
                    warn.setThresholdValue(thresholdMin);
                    warn.setUnit("mm");
                    warn.setWarnType(warnTypeCode);
                    warn.setWarnLevel(0);
                    warn.setDuration(durationHours);
                    warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());

                    Object tmObj = data.get("tm");
                    warn.setTm(toLocalDateTime(tmObj));

                    warnings.add(warn);
                    logger.info("生成报警记录 - 站号: {}, 窗口: {}, 雨量: {}, 阈值: {}",
                            cfg.getStcd(), windowName, rainfall, thresholdMin);
                }
            }

            logger.debug("窗口[{}]检测到 {} 条告警", windowName, warnings.size());
            return warnings;

        } catch (Exception e) {
            logger.error("窗口[{}]降雨计算异常", windowName, e);
            return Collections.emptyList();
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
