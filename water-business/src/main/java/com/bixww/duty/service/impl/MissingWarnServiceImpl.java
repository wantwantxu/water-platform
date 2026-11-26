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
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 缺报检测：段制缺报 / 连续缺报 / 雨量平安报。
 * 段制与平安报时段取自配置 duration；连续缺报次数取自 thresholdMin/Max。
 */
@Component
public class MissingWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(MissingWarnServiceImpl.class);
    private static final int DEFAULT_GAP_MINUTES = 5;

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行缺报检测（段制/连续/平安报）...");

            List<SsConfigWarn> configList = ssConfigWarnService.list(WarnType.getBusinessCodes(WarnType.Type.ALL_MISSING));
            if (configList.isEmpty()) {
                logger.warn("未找到任何缺报监测配置");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条缺报监测配置", configList.size());

            Map<String, String> stnmByStcd = configList.stream()
                    .filter(c -> c.getStcd() != null && c.getStnm() != null)
                    .collect(Collectors.toMap(SsConfigWarn::getStcd, SsConfigWarn::getStnm, (a, b) -> a));

            List<SsWarnLog> allWarnings = new ArrayList<>();
            allWarnings.addAll(checkPeriodicMissing(filterByType(configList, WarnType.Type.PERIODIC_MISSING), stnmByStcd));
            allWarnings.addAll(checkContinuousMissing(filterByType(configList, WarnType.Type.CONTINUOUS_MISSING), stnmByStcd));
            allWarnings.addAll(checkRainHeartbeat(filterByType(configList, WarnType.Type.HEARTBEAT_MISSING), stnmByStcd));
            return allWarnings;
        } catch (Exception e) {
            logger.error("缺报检测发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("缺报检测执行完成");
        }
    }

    private List<SsConfigWarn> filterByType(List<SsConfigWarn> configs, WarnType.Type type) {
        return configs.stream()
                .filter(c -> type.getCode().equals(c.getWarnType()))
                .collect(Collectors.toList());
    }

    private List<SsWarnLog> checkPeriodicMissing(List<SsConfigWarn> configs, Map<String, String> stnmByStcd) {
        if (configs.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            logger.info("开始段制缺报检测...");
            ZoneId zone = ZoneId.of("Asia/Shanghai");
            ZonedDateTime now = ZonedDateTime.now(zone);
            LocalDate targetDate = now.getHour() < 8 ? now.minusDays(1).toLocalDate() : now.toLocalDate();

            Map<Integer, List<SsConfigWarn>> byPeriod = configs.stream()
                    .filter(c -> c.getDuration() != null && c.getDuration() > 0)
                    .collect(Collectors.groupingBy(SsConfigWarn::getDuration));

            List<SsWarnLog> warnings = new ArrayList<>();
            for (Map.Entry<Integer, List<SsConfigWarn>> entry : byPeriod.entrySet()) {
                int period = entry.getKey();
                List<String> stcds = entry.getValue().stream().map(SsConfigWarn::getStcd).distinct().collect(Collectors.toList());
                for (Integer hour : periodHoursOf(period)) {
                    LocalDateTime periodTm = targetDate.atTime(hour, 0);
                    if (periodTm.isAfter(now.toLocalDateTime())) {
                        continue;
                    }
                    LocalDateTime windowStart = periodTm.minusMinutes(30);
                    LocalDateTime windowEnd = periodTm.plusMinutes(30);
                    List<Map<String, Object>> missingStations = warnDetectMapper.findPeriodicMissingStations(
                            stcds, periodTm, windowStart, windowEnd);
                    for (Map<String, Object> row : missingStations) {
                        SsWarnLog warn = new SsWarnLog();
                        warn.setStcd((String) row.get("stcd"));
                        warn.setStnm(stnmByStcd.get(row.get("stcd")));
                        warn.setTm(periodTm);
                        warn.setWarnType(WarnType.Type.PERIODIC_MISSING.getCode());
                        warn.setDuration(period);
                        warn.setWarnLevel(hour >= 20 ? 2 : 3);
                        warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                        warnings.add(warn);
                    }
                }
            }
            logger.info("段制缺报检测到 {} 条告警", warnings.size());
            return warnings;
        } catch (Exception e) {
            logger.error("段制缺报检测异常", e);
            return Collections.emptyList();
        }
    }

    private List<SsWarnLog> checkContinuousMissing(List<SsConfigWarn> configs, Map<String, String> stnmByStcd) {
        if (configs.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            logger.info("开始连续缺报检测...");
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime sinceHour = now.minusHours(1);
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();

            Map<String, SsConfigWarn> cfgByStcd = new HashMap<>();
            for (SsConfigWarn cfg : configs) {
                cfgByStcd.putIfAbsent(cfg.getStcd(), cfg);
            }
            List<String> stcds = new ArrayList<>(cfgByStcd.keySet());
            List<SsWarnLog> warnings = new ArrayList<>();

            // 1小时连续缺报次数
            List<Map<String, Object>> hourlyGaps = warnDetectMapper.countHourlyContinuousGaps(
                    stcds, sinceHour, now, DEFAULT_GAP_MINUTES);
            for (Map<String, Object> row : hourlyGaps) {
                String stcd = (String) row.get("stcd");
                SsConfigWarn cfg = cfgByStcd.get(stcd);
                if (cfg == null || cfg.getThresholdMin() == null) {
                    continue;
                }
                int threshold = cfg.getThresholdMin().intValue();
                Number missCount = (Number) row.get("miss_count");
                if (missCount == null || missCount.intValue() < threshold) {
                    continue;
                }
                SsWarnLog warn = new SsWarnLog();
                warn.setStcd(stcd);
                warn.setStnm(stnmByStcd.get(stcd));
                warn.setTm(toLocalDateTime(row.get("tm"), now));
                warn.setWarnType(WarnType.Type.CONTINUOUS_MISSING.getCode());
                warn.setTriggerValue(BigDecimal.valueOf(missCount.intValue()));
                warn.setThresholdValue(cfg.getThresholdMin());
                warn.setWarnLevel(3);
                warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                warnings.add(warn);
            }

            // 整点连续缺报次数
            for (SsConfigWarn cfg : cfgByStcd.values()) {
                if (cfg.getThresholdMax() == null) {
                    continue;
                }
                int threshold = cfg.getThresholdMax().intValue();
                if (threshold <= 0) {
                    continue;
                }
                int streak = countOnHourMissingStreak(cfg.getStcd(), now, threshold);
                if (streak < threshold) {
                    continue;
                }
                SsWarnLog warn = new SsWarnLog();
                warn.setStcd(cfg.getStcd());
                warn.setStnm(stnmByStcd.get(cfg.getStcd()));
                warn.setTm(now.withMinute(0).withSecond(0).withNano(0));
                warn.setWarnType(WarnType.Type.CONTINUOUS_MISSING.getCode());
                warn.setTriggerValue(BigDecimal.valueOf(streak));
                warn.setThresholdValue(cfg.getThresholdMax());
                warn.setWarnLevel(2);
                warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                warnings.add(warn);
            }

            // 兼容：若未配次数阈值，仍按当天 >5 分钟间隔检出
            List<String> fallbackStcds = cfgByStcd.values().stream()
                    .filter(c -> c.getThresholdMin() == null && c.getThresholdMax() == null)
                    .map(SsConfigWarn::getStcd)
                    .collect(Collectors.toList());
            if (!fallbackStcds.isEmpty()) {
                List<Map<String, Object>> gaps = warnDetectMapper.findContinuousMissingStations(
                        fallbackStcds, todayStart, now, DEFAULT_GAP_MINUTES);
                for (Map<String, Object> row : gaps) {
                    SsWarnLog warn = new SsWarnLog();
                    warn.setStcd((String) row.get("stcd"));
                    warn.setStnm(stnmByStcd.get(row.get("stcd")));
                    warn.setTm(toLocalDateTime(row.get("tm"), now));
                    warn.setWarnType(WarnType.Type.CONTINUOUS_MISSING.getCode());
                    warn.setWarnLevel(3);
                    warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                    warnings.add(warn);
                }
            }

            logger.info("连续缺报检测到 {} 条告警", warnings.size());
            return warnings;
        } catch (Exception e) {
            logger.error("连续缺报检测异常", e);
            return Collections.emptyList();
        }
    }

    /**
     * 从当前整点往前数，连续多少个整点窗口（±30分钟）无河道数据。
     */
    private int countOnHourMissingStreak(String stcd, LocalDateTime now, int maxCheck) {
        int streak = 0;
        LocalDateTime cursor = now.withMinute(0).withSecond(0).withNano(0);
        if (now.getMinute() < 30) {
            // 当前整点窗口尚未结束，从上一个整点开始
            cursor = cursor.minusHours(1);
        }
        for (int i = 0; i < Math.max(maxCheck, 1) + 2; i++) {
            LocalDateTime windowStart = cursor.minusMinutes(30);
            LocalDateTime windowEnd = cursor.plusMinutes(30);
            List<Map<String, Object>> missing = warnDetectMapper.findPeriodicMissingStations(
                    Collections.singletonList(stcd), cursor, windowStart, windowEnd);
            boolean miss = missing.stream().anyMatch(row -> stcd.equals(row.get("stcd")));
            if (!miss) {
                break;
            }
            streak++;
            cursor = cursor.minusHours(1);
        }
        return streak;
    }

    private List<SsWarnLog> checkRainHeartbeat(List<SsConfigWarn> configs, Map<String, String> stnmByStcd) {
        if (configs.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            logger.info("开始雨量平安报检测...");
            ZoneId zone = ZoneId.of("Asia/Shanghai");
            ZonedDateTime now = ZonedDateTime.now(zone);
            LocalDate targetDate = now.getHour() < 8 ? now.minusDays(1).toLocalDate() : now.toLocalDate();

            Map<Integer, List<SsConfigWarn>> byPeriod = configs.stream()
                    .filter(c -> c.getDuration() != null && c.getDuration() > 0)
                    .collect(Collectors.groupingBy(SsConfigWarn::getDuration));

            List<SsWarnLog> warnings = new ArrayList<>();
            for (Map.Entry<Integer, List<SsConfigWarn>> entry : byPeriod.entrySet()) {
                int period = entry.getKey();
                List<String> stcds = entry.getValue().stream().map(SsConfigWarn::getStcd).distinct().collect(Collectors.toList());
                for (Integer hour : heartbeatHoursOf(period)) {
                    LocalDateTime alertTime = targetDate.atTime(hour, 0);
                    LocalDateTime windowStart = alertTime.minusMinutes(30);
                    LocalDateTime windowEndOriginal = alertTime.plusMinutes(30);
                    if (now.toLocalDateTime().isBefore(windowEndOriginal)) {
                        continue;
                    }
                    LocalDateTime windowEnd = windowEndOriginal;
                    List<String> missingStations = warnDetectMapper.findRainHeartbeatMissingStations(
                            stcds, windowStart, windowEnd);
                    for (String stcd : missingStations) {
                        SsWarnLog warn = new SsWarnLog();
                        warn.setStcd(stcd);
                        warn.setStnm(stnmByStcd.get(stcd));
                        warn.setTm(alertTime);
                        warn.setWarnType(WarnType.Type.HEARTBEAT_MISSING.getCode());
                        warn.setDuration(period);
                        warn.setWarnLevel(3);
                        warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                        warnings.add(warn);
                    }
                }
            }
            logger.info("生成 {} 条平安报缺报告警记录", warnings.size());
            return warnings;
        } catch (Exception e) {
            logger.error("雨量平安报检测异常", e);
            return Collections.emptyList();
        }
    }

    /** 河道站报汛段制对应整点小时 */
    static List<Integer> periodHoursOf(int sections) {
        switch (sections) {
            case 1:
                return Collections.singletonList(8);
            case 2:
                return Arrays.asList(8, 20);
            case 4:
                return Arrays.asList(2, 8, 14, 20);
            case 8:
                return Arrays.asList(2, 5, 8, 11, 14, 17, 20, 23);
            case 12:
                return IntStream.range(0, 12).map(i -> i * 2).boxed().collect(Collectors.toList());
            case 24:
                return IntStream.range(0, 24).boxed().collect(Collectors.toList());
            default:
                return Arrays.asList(2, 8, 14, 20);
        }
    }

    /** 雨量平安报段制 */
    static List<Integer> heartbeatHoursOf(int sections) {
        if (sections <= 1) {
            return Collections.singletonList(8);
        }
        return Arrays.asList(8, 20);
    }

    private LocalDateTime toLocalDateTime(Object value, LocalDateTime fallback) {
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toLocalDateTime();
        }
        return fallback;
    }

}
