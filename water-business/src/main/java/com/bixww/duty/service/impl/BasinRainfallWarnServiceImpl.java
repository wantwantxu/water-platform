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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 流域雨量预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 */
@Component
public class BasinRainfallWarnServiceImpl extends WarnBaseService {

    private static final Logger logger = LoggerFactory.getLogger(BasinRainfallWarnServiceImpl.class);
    private static final List<Integer> MONITOR_DURATIONS = Arrays.asList(3, 6, 12);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行流域雨量预警检查...");

            List<SsConfigWarn> configList = ssConfigWarnService.list(
                    Collections.singletonList(WarnType.Type.BASIN_RAIN.getCode()));
            configList.removeIf(cfg -> cfg.getThresholdMin() == null || cfg.getDuration() == null);
            if (configList.isEmpty()) {
                logger.warn("未找到任何流域雨量报警配置，终止执行");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条流域雨量报警配置", configList.size());

            // 1. 读取流域雨量站点权重配置
            List<Map<String, Object>> weights = warnDetectMapper.findBasinRainWeights();
            if (weights.isEmpty()) {
                logger.warn("未找到流域雨量站点权重配置，终止执行");
                return Collections.emptyList();
            }

            // 2. 构建权重映射：basinCode -> [(stcd, weightValue)]
            Map<String, String> basinNames = new HashMap<>();
            Map<String, List<double[]>> weightMap = new HashMap<>(); // basinCode -> [stcd_index, weight]
            Map<String, String> stcdByIndex = new HashMap<>();  // 临时索引映射

            // 先收集所有权重站点（查询仅扫这些站，避免全站时间窗聚合超时）
            Set<String> allStcds = new HashSet<>();
            for (Map<String, Object> w : weights) {
                String basinCode = (String) w.get("basincCode");
                String stcd = (String) w.get("stcd");
                BigDecimal weightValue = toBigDecimal(w.get("weightValue"));
                basinNames.put(basinCode, (String) w.get("basinName"));
                if (stcd != null) {
                    allStcds.add(stcd);
                }

                weightMap.computeIfAbsent(basinCode, k -> new ArrayList<>())
                        .add(new double[]{0, weightValue != null ? weightValue.doubleValue() : 0});
                // 存储 stcd 的位置
                int idx = weightMap.get(basinCode).size() - 1;
                stcdByIndex.put(basinCode + "_" + idx, stcd);
            }
            if (allStcds.isEmpty()) {
                logger.warn("流域雨量权重配置中无有效站点，终止执行");
                return Collections.emptyList();
            }
            List<String> stcdList = new ArrayList<>(allStcds);

            // 只查配置里实际用到的时长，避免无用的 3/6/12h 白跑
            Set<Integer> durations = new TreeSet<>();
            for (SsConfigWarn cfg : configList) {
                Integer duration = cfg.getDuration();
                if (duration != null && MONITOR_DURATIONS.contains(duration)) {
                    durations.add(duration);
                }
            }
            if (durations.isEmpty()) {
                logger.warn("流域雨量配置时长不在支持范围 {} 内，终止执行", MONITOR_DURATIONS);
                return Collections.emptyList();
            }

            List<SsWarnLog> warnList = new ArrayList<>();

            for (Integer durationHour : durations) {
                // 3. 计算权重站点累计降雨量
                LocalDateTime since = LocalDateTime.now().minusHours(durationHour);
                List<Map<String, Object>> stationRainData =
                        warnDetectMapper.calcStationRainfallForBasin(since, stcdList);
                Map<String, BigDecimal> stationRainMap = new HashMap<>();
                LocalDateTime maxTm = null;
                for (Map<String, Object> row : stationRainData) {
                    String stcd = (String) row.get("stcd");
                    BigDecimal rain = toBigDecimal(row.get("station_rain"));
                    stationRainMap.put(stcd, rain != null ? rain : BigDecimal.ZERO);
                    LocalDateTime tm = toLocalDateTime(row.get("tm"));
                    if (tm != null && (maxTm == null || tm.isAfter(maxTm))) {
                        maxTm = tm;
                    }
                }

                // 4. 计算各流域面雨量
                Map<String, BigDecimal> basinRainfall = new HashMap<>();
                for (Map.Entry<String, List<double[]>> entry : weightMap.entrySet()) {
                    String basinCode = entry.getKey();
                    List<double[]> basinWeights = entry.getValue();
                    double totalRain = 0;
                    for (int i = 0; i < basinWeights.size(); i++) {
                        String stcd = stcdByIndex.get(basinCode + "_" + i);
                        BigDecimal rain = stationRainMap.getOrDefault(stcd, BigDecimal.ZERO);
                        double weight = basinWeights.get(i)[1];
                        totalRain += weight * rain.doubleValue();
                    }
                    basinRainfall.put(basinCode, toScaledDecimal(totalRain));
                }

                // 5. 与配置对比
                for (SsConfigWarn cfg : configList) {
                    if (cfg.getDuration() == null || cfg.getDuration() != durationHour) {
                        continue;
                    }
                    BigDecimal rainfall = basinRainfall.get(cfg.getStcd());
                    if (rainfall == null) continue;

                    if (rainfall.compareTo(cfg.getThresholdMin()) >= 0) {
                        SsWarnLog warn = new SsWarnLog();
                        warn.setStcd(cfg.getStcd());
                        warn.setStnm(basinNames.get(cfg.getStcd()));
                        warn.setTriggerValue(rainfall);
                        warn.setThresholdValue(cfg.getThresholdMin());
                        warn.setUnit("mm");
                        warn.setTm(maxTm != null ? maxTm.withNano(0) : LocalDateTime.now().withNano(0));
                        warn.setWarnType(WarnType.Type.BASIN_RAIN.getCode());
                        warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setWarnLevel(0);
                        warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setDuration(durationHour);

                        warnList.add(warn);
                        logger.info("生成流域雨量报警 - 流域: {}, 时长: {}h, 雨量: {}, 阈值: {}",
                                cfg.getStcd(), durationHour, rainfall, cfg.getThresholdMin());
                    }
                }
            }

            return warnList;

        } catch (Exception e) {
            logger.error("流域雨量预警检查发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("流域雨量预警检查执行结束");
        }
    }

    private BigDecimal toScaledDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal) return ((BigDecimal) value).setScale(3, RoundingMode.HALF_UP);
        return new BigDecimal(value.toString()).setScale(3, RoundingMode.HALF_UP);
    }

    private BigDecimal toScaledDecimal(double value) {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP);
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
