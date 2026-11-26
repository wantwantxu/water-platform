package com.bixww.duty.service.impl;

import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.duty.config.ThresholdFields;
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
 * 阈值预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 */
@Component
public class OverThresholdWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(OverThresholdWarnServiceImpl.class);

    /** 超限阶梯（起涨～超保证）；枯水已由 {@link DryColorWarnServiceImpl} 负责 */
    private static final List<String> THRESHOLD_LEVELS = WarnType.getBusinessCodes(WarnType.Type.ALL_OVER);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行阈值预警检查（水位5级+流量5级）...");

            // 1. 获取10级阈值配置
            List<SsConfigWarn> configList = ssConfigWarnService.list(THRESHOLD_LEVELS);
            if (configList.isEmpty()) {
                logger.warn("未找到阈值配置，终止执行");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条阈值配置", configList.size());

            // 2. 读取实时数据（每站取最新一条，最近15分钟）
            LocalDateTime since = LocalDateTime.now().minusMinutes(15);
            List<Map<String, Object>> realtimeData = warnDetectMapper.findLatestRiverData(since);
            if (realtimeData.isEmpty()) {
                logger.warn("未获取到实时数据");
                return Collections.emptyList();
            }
            logger.info("实时数据量: {}", realtimeData.size());

            // 3. 构建站点数据映射
            Map<String, Map<String, Object>> dataByStcd = realtimeData.stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("stcd"),
                            row -> row,
                            (a, b) -> a));

            // 4. 构建配置矩阵：stcd -> warnType -> 超限阈值（thresholdMin），以及 stcd -> stnm
            Map<String, Map<String, BigDecimal>> configMatrix = new HashMap<>();
            Map<String, String> stnmByStcd = new HashMap<>();
            for (SsConfigWarn cfg : configList) {
                BigDecimal over = ThresholdFields.resolveOverLimit(cfg);
                if (over == null) {
                    continue;
                }
                configMatrix.computeIfAbsent(cfg.getStcd(), k -> new HashMap<>())
                        .put(cfg.getWarnType(), over);
                if (cfg.getStnm() != null) {
                    stnmByStcd.putIfAbsent(cfg.getStcd(), cfg.getStnm());
                }
            }

            // 5. 逐站逐类型判断
            List<SsWarnLog> warnList = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : dataByStcd.entrySet()) {
                String stcd = entry.getKey();
                Map<String, Object> data = entry.getValue();
                Map<String, BigDecimal> thresholds = configMatrix.get(stcd);
                if (thresholds == null || thresholds.isEmpty()) {
                    continue;
                }

                BigDecimal z = toBigDecimal(data.get("z"));
                BigDecimal q = toBigDecimal(data.get("q"));
                LocalDateTime tm = toLocalDateTime(data.get("tm"));

                // 水位分级判断
                String waterWarnLevel = determineWaterLevel(z, thresholds);
                // 流量分级判断
                String flowWarnLevel = determineFlowLevel(q, thresholds);

                boolean waterAbnormal = !"normal".equals(waterWarnLevel);
                boolean flowAbnormal = !"normal".equals(flowWarnLevel);
                if (!waterAbnormal && !flowAbnormal) {
                    continue; // 两者都是正常（枯水已由 DryColorWarnServiceImpl 负责）
                }

                // 水位、流量各自超限时分别记日志，首页「超阈值」= 超水位 + 超流量合计
                if (waterAbnormal) {
                    SsWarnLog waterWarn = new SsWarnLog();
                    waterWarn.setStcd(stcd);
                    waterWarn.setStnm(stnmByStcd.get(stcd));
                    waterWarn.setTm(tm);
                    waterWarn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    waterWarn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                    waterWarn.setWarnType(waterWarnLevel);
                    waterWarn.setTriggerValue(z);
                    waterWarn.setWarnLevel(getWarnLevel(waterWarnLevel));
                    waterWarn.setThresholdValue(thresholds.get(waterWarnLevel));
                    warnList.add(waterWarn);
                }
                if (flowAbnormal) {
                    SsWarnLog flowWarn = new SsWarnLog();
                    flowWarn.setStcd(stcd);
                    flowWarn.setStnm(stnmByStcd.get(stcd));
                    flowWarn.setTm(tm);
                    flowWarn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    flowWarn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                    flowWarn.setWarnType(flowWarnLevel);
                    flowWarn.setTriggerValue(q);
                    flowWarn.setWarnLevel(getWarnLevel(flowWarnLevel));
                    flowWarn.setThresholdValue(thresholds.get(flowWarnLevel));
                    warnList.add(flowWarn);
                }
            }

            return warnList;

        } catch (Exception e) {
            logger.error("10级阈值预警检查发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("10级阈值预警检查执行完成");
        }
    }

    private String determineWaterLevel(BigDecimal z, Map<String, BigDecimal> thresholds) {
        if (z == null) return "normal";

        BigDecimal overGuarantee = thresholds.get(WarnType.Type.WATER_OVER_GUARANTEE.getCode());
        BigDecimal overWarning = thresholds.get(WarnType.Type.WATER_OVER_WARNING.getCode());
        BigDecimal visibleRise = thresholds.get(WarnType.Type.WATER_VISIBLE_RISE.getCode());
        BigDecimal startRise = thresholds.get(WarnType.Type.WATER_START_RISE.getCode());

        if (overGuarantee != null && z.compareTo(overGuarantee) >= 0) {
            return WarnType.Type.WATER_OVER_GUARANTEE.getCode();
        }
        if (overWarning != null && z.compareTo(overWarning) >= 0) {
            return WarnType.Type.WATER_OVER_WARNING.getCode();
        }
        if (visibleRise != null && z.compareTo(visibleRise) >= 0) {
            return WarnType.Type.WATER_VISIBLE_RISE.getCode();
        }
        if (startRise != null && z.compareTo(startRise) >= 0) {
            return WarnType.Type.WATER_START_RISE.getCode();
        }
        // 枯水判断已移交 DryColorWarnServiceImpl
        return "normal";
    }

    private String determineFlowLevel(BigDecimal q, Map<String, BigDecimal> thresholds) {
        if (q == null) return "normal";

        BigDecimal overGuarantee = thresholds.get(WarnType.Type.FLOW_OVER_GUARANTEE.getCode());
        BigDecimal overWarning = thresholds.get(WarnType.Type.FLOW_OVER_WARNING.getCode());
        BigDecimal visibleRise = thresholds.get(WarnType.Type.FLOW_VISIBLE_RISE.getCode());
        BigDecimal startRise = thresholds.get(WarnType.Type.FLOW_START_RISE.getCode());

        if (overGuarantee != null && q.compareTo(overGuarantee) >= 0) {
            return WarnType.Type.FLOW_OVER_GUARANTEE.getCode();
        }
        if (overWarning != null && q.compareTo(overWarning) >= 0) {
            return WarnType.Type.FLOW_OVER_WARNING.getCode();
        }
        if (visibleRise != null && q.compareTo(visibleRise) >= 0) {
            return WarnType.Type.FLOW_VISIBLE_RISE.getCode();
        }
        if (startRise != null && q.compareTo(startRise) >= 0) {
            return WarnType.Type.FLOW_START_RISE.getCode();
        }
        // 枯水判断已移交 DryColorWarnServiceImpl
        return "normal";
    }

    private int getWarnLevel(String warnType) {
        switch (warnType) {
            case "water_over_guarantee":
            case "flow_over_guarantee":
                return 1; // 红色预警
            case "water_over_warning":
            case "flow_over_warning":
                return 2; // 橙色预警
            case "water_visible_rise":
            case "flow_visible_rise":
                return 3; // 黄色预警
            case "water_start_rise":
            case "flow_start_rise":
                return 4; // 蓝色预警
            default:
                return 0; // 未知级别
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
