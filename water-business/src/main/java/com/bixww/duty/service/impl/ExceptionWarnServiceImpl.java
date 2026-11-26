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
 * 异常告警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 */
@Component
public class ExceptionWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(ExceptionWarnServiceImpl.class);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行异常告警任务...");

            // 1. 获取异常报警配置
            List<SsConfigWarn> configList = ssConfigWarnService.list(
                    WarnType.getBusinessCodes(WarnType.Type.POWERSTATION_WATER_CHANGE));

            if (configList.isEmpty()) {
                logger.warn("未找到任何异常报警配置");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条异常报警配置", configList.size());

            // 2. 获取有效测站
            List<String> stationIds = configList.stream()
                    .map(SsConfigWarn::getStcd)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            if (stationIds.isEmpty()) {
                logger.warn("未配置异常报警水位跳变检测的测站，跳过检测");
                return Collections.emptyList();
            }

            // 3. 读取水电站实时数据（从GP数据源）
            List<Map<String, Object>> stationData = readStationData(stationIds);
            if (stationData.isEmpty()) {
                logger.warn("未获取到水电站实时数据");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条水电站实时数据", stationData.size());

            // 4. 执行检测
            return checkWaterLevelJump(configList, stationData);

        } catch (Exception e) {
            logger.error("异常报警发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("异常报警执行完成");
        }
    }

    /**
     * 从GP数据源读取水电站数据。
     * <p>数据源切换通过 {@link WarnDetectMapper#findExceptionStationData} 上的 @DS("gp") 实现，
     * 不在此处标注——private 方法上的 @DS 会因 AOP 不拦截而失效。</p>
     */
    private List<Map<String, Object>> readStationData(List<String> stationIds) {
        LocalDateTime since = LocalDateTime.now().minusHours(1);
        return warnDetectMapper.findExceptionStationData(stationIds, since);
    }

    /**
     * 水位跳变检测
     */
    private List<SsWarnLog> checkWaterLevelJump(List<SsConfigWarn> configs, List<Map<String, Object>> stationData) {
        try {
            logger.info("开始异常报警水位跳变检测...");

            // 构建配置映射：stationId -> (minThreshold, maxThreshold)，以及 stationId -> stnm（用于告警通知）
            Map<String, BigDecimal> minThresholdMap = new HashMap<>();
            Map<String, BigDecimal> maxThresholdMap = new HashMap<>();
            Map<String, String> stnmByStcd = new HashMap<>();
            for (SsConfigWarn cfg : configs) {
                if (cfg.getStcd() != null) {
                    if (cfg.getThresholdMin() != null) minThresholdMap.put(cfg.getStcd(), cfg.getThresholdMin());
                    if (cfg.getThresholdMax() != null) maxThresholdMap.put(cfg.getStcd(), cfg.getThresholdMax());
                    if (cfg.getStnm() != null) stnmByStcd.putIfAbsent(cfg.getStcd(), cfg.getStnm());
                }
            }

            // 按站点分组，按时间排序
            Map<String, List<Map<String, Object>>> byStation = stationData.stream()
                    .filter(row -> row.get("gp_syshuiwei") != null)
                    .collect(Collectors.groupingBy(row -> (String) row.get("gp_stationid")));

            List<SsWarnLog> warnList = new ArrayList<>();

            for (Map.Entry<String, List<Map<String, Object>>> entry : byStation.entrySet()) {
                String stationId = entry.getKey();
                BigDecimal minThreshold = minThresholdMap.get(stationId);
                if (minThreshold == null) continue;

                // 按时间排序
                List<Map<String, Object>> rows = entry.getValue();
                rows.sort((a, b) -> {
                    LocalDateTime ta = toLocalDateTime(a.get("gp_time"));
                    LocalDateTime tb = toLocalDateTime(b.get("gp_time"));
                    if (ta == null || tb == null) return 0;
                    return ta.compareTo(tb);
                });

                // 计算相邻数据变化
                for (int i = 1; i < rows.size(); i++) {
                    Map<String, Object> prev = rows.get(i - 1);
                    Map<String, Object> cur = rows.get(i);

                    BigDecimal prevWater = toBigDecimal(prev.get("gp_syshuiwei"));
                    BigDecimal curWater = toBigDecimal(cur.get("gp_syshuiwei"));
                    LocalDateTime prevTime = toLocalDateTime(prev.get("gp_time"));
                    LocalDateTime curTime = toLocalDateTime(cur.get("gp_time"));

                    if (prevWater == null || curWater == null || prevTime == null || curTime == null) {
                        continue;
                    }

                    // 严格5±1分钟间隔
                    long diffMinutes = java.time.Duration.between(prevTime, curTime).toMinutes();
                    if (diffMinutes < 4 || diffMinutes > 6) continue;

                    BigDecimal waterDiff = curWater.subtract(prevWater).abs();

                    // 检查跳变阈值
                    BigDecimal maxThreshold = maxThresholdMap.get(stationId);
                    boolean aboveMin = waterDiff.compareTo(minThreshold) > 0;
                    boolean belowMax = maxThreshold == null || waterDiff.compareTo(maxThreshold) < 0;

                    if (aboveMin && belowMax) {
                        SsWarnLog warn = new SsWarnLog();
                        warn.setStcd(stationId);
                        warn.setStnm(stnmByStcd.get(stationId));
                        warn.setTm(curTime);
                        warn.setWarnType(WarnType.Type.POWERSTATION_WATER_CHANGE.getCode());
                        warn.setTriggerValue(waterDiff);
                        warn.setThresholdValue(minThreshold);
                        warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                        warnList.add(warn);
                    }
                }
            }

            logger.info("检测到 {} 条水位跳变告警", warnList.size());
            return warnList;

        } catch (Exception e) {
            logger.error("异常报警水位跳变检测异常", e);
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
