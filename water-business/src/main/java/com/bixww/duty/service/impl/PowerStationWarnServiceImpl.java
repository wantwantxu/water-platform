package com.bixww.duty.service.impl;

import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.duty.config.GpDataSourceConfig;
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
 * 水电站预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 * GP 数据源通过 @DS("gp") 切换
 */
@Component
public class PowerStationWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(PowerStationWarnServiceImpl.class);

    // 涨幅检测窗口：30 分钟（业务需求“半小时内涨幅达到阈值”）
    private static final int WARN_DETECTION_WINDOW_MINUTES = 30;
    private static final long WARN_DETECTION_WINDOW_SECONDS = WARN_DETECTION_WINDOW_MINUTES * 60L;
    // 读数据回看时长必须 >= 检测窗口，确保 30 分钟窗口数据能被 SQL 取到
    private static final int RECENT_DATA_LOOKBACK_MINUTES = WARN_DETECTION_WINDOW_MINUTES;
    // 同站点同方向去重窗口：30 分钟内只通知一次，避免秒级撞键导致漏发或轰炸
    private static final long DEDUP_WINDOW_SECONDS = WARN_DETECTION_WINDOW_SECONDS;
    // 时间比较容差：窗口起点附近的数据点允许 N 秒误差，避免刚好卡在 30 分钟边界的数据被漏掉
    private static final long WINDOW_EDGE_TOLERANCE_SECONDS = 30L;

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    /**
     * 流量变幅去重缓存：key = stcd|warnType，value = 最近一次命中告警的毫秒时间戳。
     * <p>单机内存缓存（@Component 单例），用于在去重窗口内对同站点同方向的告警去重。
     * 不持久化，服务重启后清空——重启后首条告警可正常发出。</p>
     */
    private final Map<String, Long> recentFlowChangeHitMap = new HashMap<>();

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行水电站监测告警任务...");

            // 1. 获取所有水电站配置
            List<SsConfigWarn> configList = ssConfigWarnService.list(
                    WarnType.getBusinessCodes(WarnType.Type.ALL_POWERSTATION));

            if (configList.isEmpty()) {
                logger.warn("未找到任何水电站阈值配置");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条水电站配置", configList.size());

            // 2. 获取配置中的站点ID列表
            List<String> configStationIds = configList.stream()
                    .map(SsConfigWarn::getStcd)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            if (configStationIds.isEmpty()) {
                logger.warn("配置中没有有效的站点ID");
                return Collections.emptyList();
            }

            // 3. 读取水电站实时数据（使用GP数据源）
            List<Map<String, Object>> stationData = readStationData(configStationIds);
            if (stationData.isEmpty()) {
                logger.warn("未获取到水电站实时数据");
                return Collections.emptyList();
            }
            logger.info("获取到 {} 条水电站实时数据", stationData.size());

            // 4. 执行各类检测
            List<SsWarnLog> allWarnings = new ArrayList<>();
            allWarnings.addAll(checkFlowThreshold(configList, stationData));
            allWarnings.addAll(checkWaterLevelThreshold(configList, stationData));
            allWarnings.addAll(checkFlowChangeRate(configList, stationData));

            return allWarnings;

        } catch (Exception e) {
            logger.error("水电站监测发生严重错误", e);
            return Collections.emptyList();
        } finally {
            logger.info("水电站监测执行完成");
        }
    }

    /**
     * 从GP数据源读取水电站数据。
     * <p>数据源切换通过 {@link WarnDetectMapper#findPowerStationRecentData} 上的 @DS("gp") 实现，
     * 不在此处标注——private 方法上的 @DS 会因 AOP 不拦截而失效，导致查询落到 master 库。</p>
     */
    private List<Map<String, Object>> readStationData(List<String> stationIds) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(RECENT_DATA_LOOKBACK_MINUTES);
        return warnDetectMapper.findPowerStationRecentData(stationIds, since);
    }

    /**
     * 流量阈值检测
     */
    private List<SsWarnLog> checkFlowThreshold(List<SsConfigWarn> configs, List<Map<String, Object>> stationData) {
        try {
            logger.info("开始流量阈值检测...");

            // 获取最新一条数据（每站取最新）
            Map<String, Map<String, Object>> latestByStation = getLatestStationData(stationData);

            // 过滤出流量超限配置（阈值写在 thresholdMin）
            Map<String, SsConfigWarn> flowOverConfigs = configs.stream()
                    .filter(c -> WarnType.Type.POWERSTATION_FLOW_OVER.getCode().equals(c.getWarnType()))
                    .filter(c -> c.getStcd() != null && c.getThresholdMin() != null)
                    .collect(Collectors.toMap(SsConfigWarn::getStcd, c -> c, (a, b) -> a));

            List<SsWarnLog> warnList = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : latestByStation.entrySet()) {
                String gpSwcode = entry.getKey();
                SsConfigWarn cfg = flowOverConfigs.get(gpSwcode);
                if (cfg == null) continue;

                Map<String, Object> data = entry.getValue();
                BigDecimal gpLiuliang = toBigDecimal(data.get("gp_liuliang"));
                if (gpLiuliang == null) continue;

                // 超限约定：阈值在 thresholdMin；勿回落 thresholdMax（水位超限配置的 max 是正常蓄水位）
                BigDecimal threshold = cfg.getThresholdMin();
                if (threshold == null) continue;

                if (gpLiuliang.compareTo(threshold) > 0) {
                    SsWarnLog warn = new SsWarnLog();
                    warn.setStcd(gpSwcode);
                    warn.setStnm(cfg.getStnm());
                    warn.setTm(toLocalDateTime(data.get("gp_time")));
                    warn.setTriggerValue(gpLiuliang);
                    warn.setRtValue(gpLiuliang);
                    warn.setThresholdValue(threshold);
                    warn.setWarnType(WarnType.Type.POWERSTATION_FLOW_OVER.getCode());
                    warn.setWarnLevel(1);
                    warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                    warnList.add(warn);
                }
            }

            logger.info("检测到 {} 条流量阈值告警", warnList.size());
            return warnList;

        } catch (Exception e) {
            logger.error("流量阈值检测异常", e);
            return Collections.emptyList();
        }
    }

    /**
     * 水位阈值检测
     */
    private List<SsWarnLog> checkWaterLevelThreshold(List<SsConfigWarn> configs, List<Map<String, Object>> stationData) {
        try {
            logger.info("开始水位阈值检测...");

            Map<String, Map<String, Object>> latestByStation = getLatestStationData(stationData);

            Map<String, SsConfigWarn> waterOverConfigs = configs.stream()
                    .filter(c -> WarnType.Type.POWERSTATION_WATER_OVER.getCode().equals(c.getWarnType()))
                    .filter(c -> c.getStcd() != null && c.getThresholdMin() != null)
                    .collect(Collectors.toMap(SsConfigWarn::getStcd, c -> c, (a, b) -> a));

            long waterOverWithoutMin = configs.stream()
                    .filter(c -> WarnType.Type.POWERSTATION_WATER_OVER.getCode().equals(c.getWarnType()))
                    .filter(c -> c.getStcd() != null && c.getThresholdMin() == null)
                    .count();
            if (waterOverWithoutMin > 0) {
                logger.warn("有 {} 条电站水位超限配置仅有正常蓄水位(thresholdMax)而无超限阈值(thresholdMin)，无法检测报警",
                        waterOverWithoutMin);
            }

            List<SsWarnLog> warnList = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : latestByStation.entrySet()) {
                String gpSwcode = entry.getKey();
                SsConfigWarn cfg = waterOverConfigs.get(gpSwcode);
                if (cfg == null) continue;

                Map<String, Object> data = entry.getValue();
                BigDecimal gpSyshuiwei = toBigDecimal(data.get("gp_syshuiwei"));
                if (gpSyshuiwei == null) continue;

                if (gpSyshuiwei.compareTo(cfg.getThresholdMin()) > 0) {
                    SsWarnLog warn = new SsWarnLog();
                    warn.setStcd(gpSwcode);
                    String stnm = cfg.getStnm();
                    if (stnm == null || stnm.trim().isEmpty()) {
                        Object gpName = data.get("gp_name");
                        stnm = gpName == null ? null : String.valueOf(gpName);
                    }
                    warn.setStnm(stnm);
                    warn.setTm(toLocalDateTime(data.get("gp_time")));
                    warn.setTriggerValue(gpSyshuiwei);
                    warn.setRtValue(gpSyshuiwei);
                    warn.setThresholdValue(cfg.getThresholdMin());
                    warn.setWarnType(WarnType.Type.POWERSTATION_WATER_OVER.getCode());
                    warn.setWarnLevel(1);
                    warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                    warnList.add(warn);
                }
            }

            logger.info("检测到 {} 条水位阈值告警", warnList.size());
            return warnList;

        } catch (Exception e) {
            logger.error("水位阈值检测异常", e);
            return Collections.emptyList();
        }
    }

    /**
     * 流量变幅检测（滑动窗口算法）。
     * <p>业务需求：30 分钟窗口内，流量涨幅（窗口内 max-min 绝对差）达到阈值即报警。</p>
     * <p>当前值取窗口内最新一帧，30 分钟前的值取窗口内最早一帧，二者构成"起止对比"；
     * 同时记录窗口内 max/min，用于按方向（上涨/下跌）匹配阈值配置。</p>
     * <p>报警时间(tm)使用数据时间(最新帧的 gp_time)，配合去重窗口避免秒级撞键漏发通知。</p>
     */
    private List<SsWarnLog> checkFlowChangeRate(List<SsConfigWarn> configs, List<Map<String, Object>> stationData) {
        try {
            logger.info("开始{}分钟流量变化检测（滑动窗口）...", WARN_DETECTION_WINDOW_MINUTES);

            // 过滤有效测站配置
            List<String> stationIds = configs.stream()
                    .map(SsConfigWarn::getStcd)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            if (stationIds.isEmpty()) {
                logger.warn("无有效测站配置，跳过检测");
                return Collections.emptyList();
            }

            // 过滤有效测站数据
            List<Map<String, Object>> stationFiltered = stationData.stream()
                    .filter(row -> stationIds.contains(row.get("gp_swcode")))
                    .filter(row -> row.get("gp_liuliang") != null)
                    .collect(Collectors.toList());

            if (stationFiltered.isEmpty()) {
                logger.info("窗口内无有效流量数据，跳过检测");
                return Collections.emptyList();
            }

            // 以当前时间为锚点，计算[now-窗口, now]区间内的数据（窗口边界留容差，避免边界点被漏掉）
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime windowStart = now.minusSeconds(WARN_DETECTION_WINDOW_SECONDS);

            List<Map<String, Object>> windowData = stationFiltered.stream()
                    .filter(row -> {
                        LocalDateTime gpTime = toLocalDateTime(row.get("gp_time"));
                        if (gpTime == null) {
                            return false;
                        }
                        // 窗口下界放宽一个容差，确保 30 分钟前的数据点不因微秒级误差被丢弃
                        LocalDateTime windowStartWithTolerance = windowStart.minusSeconds(WINDOW_EDGE_TOLERANCE_SECONDS);
                        return !gpTime.isBefore(windowStartWithTolerance) && !gpTime.isAfter(now);
                    })
                    .collect(Collectors.toList());

            if (windowData.isEmpty()) {
                logger.info("时间窗口内无数据，跳过检测");
                return Collections.emptyList();
            }

            // 按站点分组
            Map<String, List<Map<String, Object>>> byStation = windowData.stream()
                    .collect(Collectors.groupingBy(row -> (String) row.get("gp_swcode")));

            List<SsWarnLog> warnList = new ArrayList<>();

            for (Map.Entry<String, List<Map<String, Object>>> entry : byStation.entrySet()) {
                String gpSwcode = entry.getKey();
                List<Map<String, Object>> rows = entry.getValue();

                // 追踪窗口首尾帧（按时间排序），用于计算"30 分钟前值 -> 当前值"的涨跌
                Map<String, Object> earliestRow = null;
                Map<String, Object> latestRow = null;
                LocalDateTime earliestTime = null;
                LocalDateTime latestTime = null;
                String gpName = null;

                for (Map<String, Object> row : rows) {
                    BigDecimal flow = toBigDecimal(row.get("gp_liuliang"));
                    LocalDateTime gpTime = toLocalDateTime(row.get("gp_time"));
                    if (flow == null) {
                        continue;
                    }

                    if (gpName == null) {
                        gpName = (String) row.get("gp_name");
                    }

                    // 追踪窗口内时间最早 / 最新的两帧，作为"30 分钟前值"与"当前值"
                    if (earliestTime == null || (gpTime != null && gpTime.isBefore(earliestTime))) {
                        earliestTime = gpTime;
                        earliestRow = row;
                    }
                    if (latestTime == null || (gpTime != null && gpTime.isAfter(latestTime))) {
                        latestTime = gpTime;
                        latestRow = row;
                    }
                }

                BigDecimal earliestFlow = toBigDecimal(earliestRow.get("gp_liuliang"));
                BigDecimal latestFlow = toBigDecimal(latestRow.get("gp_liuliang"));
                if (earliestFlow == null || latestFlow == null) {
                    continue;
                }

                // 涨幅 = 首尾帧之差的绝对值（当前值 - 30 分钟前值），量纲与阈值一致（m³/s）
                // 幅度与方向统一用同一对首尾帧，避免被窗口内单个毛刺/尖峰放大
                BigDecimal flowChange = latestFlow.subtract(earliestFlow);
                if (flowChange.compareTo(BigDecimal.ZERO) == 0) {
                    continue;
                }
                BigDecimal flowChangeAbs = flowChange.abs();
                boolean isUp = flowChange.compareTo(BigDecimal.ZERO) > 0;

                // 去重：同站点同方向在去重窗口内只产生一条告警（避免秒级撞键漏发或轰炸）
                String dedupKey = gpSwcode + "|" + (isUp
                        ? WarnType.Type.POWERSTATION_FLOW_UP.getCode()
                        : WarnType.Type.POWERSTATION_FLOW_DOWN.getCode());
                Long lastHitTs = recentFlowChangeHitMap.get(dedupKey);
                long nowMillis = System.currentTimeMillis();
                if (lastHitTs != null && (nowMillis - lastHitTs) < DEDUP_WINDOW_SECONDS * 1000L) {
                    logger.info("命中{}秒去重窗口，跳过流量变幅告警：dedupKey={}", DEDUP_WINDOW_SECONDS, dedupKey);
                    continue;
                }

                // 匹配配置
                for (SsConfigWarn cfg : configs) {
                    if (!gpSwcode.equals(cfg.getStcd()) || cfg.getThresholdMin() == null) {
                        continue;
                    }

                    String warnTypeCode = cfg.getWarnType();
                    BigDecimal thresholdMin = cfg.getThresholdMin();

                    boolean matchUp = WarnType.Type.POWERSTATION_FLOW_UP.getCode().equals(warnTypeCode)
                            && isUp && flowChangeAbs.compareTo(thresholdMin) > 0;
                    boolean matchDown = WarnType.Type.POWERSTATION_FLOW_DOWN.getCode().equals(warnTypeCode)
                            && !isUp && flowChangeAbs.compareTo(thresholdMin) > 0;

                    if (matchUp || matchDown) {
                        SsWarnLog warn = new SsWarnLog();
                        warn.setStcd(gpSwcode);
                        warn.setStnm(cfg.getStnm());
                        // tm 使用数据时间（窗口最新帧的 gp_time），而非检测时间，避免秒级撞键导致重复告警被吞
                        warn.setTm(latestTime != null ? latestTime : LocalDateTime.now());
                        warn.setTriggerValue(flowChangeAbs);
                        warn.setRtValue(latestFlow);
                        warn.setThresholdValue(thresholdMin);
                        warn.setWarnType(isUp ? WarnType.Type.POWERSTATION_FLOW_UP.getCode()
                                : WarnType.Type.POWERSTATION_FLOW_DOWN.getCode());
                        warn.setWarnLevel(flowChangeAbs.compareTo(thresholdMin.multiply(new BigDecimal(2))) > 0 ? 2 : 1);
                        warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                        warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                        warnList.add(warn);

                        // 记录本次命中时间，供去重窗口判定
                        recentFlowChangeHitMap.put(dedupKey, nowMillis);
                        logger.info("检测到流量变幅告警：stcd={}, 方向={}, 涨幅={}, 阈值={}, 数据时间={}",
                                gpSwcode, isUp ? "上涨" : "下跌", flowChangeAbs, thresholdMin, warn.getTm());
                        break; // 每站点每种方向只保留一条
                    }
                }
            }

            logger.info("本次检测新增 {} 条流量变幅告警", warnList.size());
            return warnList;

        } catch (Exception e) {
            logger.error("流量变化检测异常", e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取每站最新一条数据
     */
    private Map<String, Map<String, Object>> getLatestStationData(List<Map<String, Object>> stationData) {
        Map<String, Map<String, Object>> latestByStation = new LinkedHashMap<>();
        for (Map<String, Object> row : stationData) {
            String gpSwcode = (String) row.get("gp_swcode");
            LocalDateTime gpTime = toLocalDateTime(row.get("gp_time"));
            Map<String, Object> existing = latestByStation.get(gpSwcode);
            if (existing == null) {
                latestByStation.put(gpSwcode, row);
            } else {
                LocalDateTime existingTime = toLocalDateTime(existing.get("gp_time"));
                if (gpTime != null && existingTime != null && gpTime.isAfter(existingTime)) {
                    latestByStation.put(gpSwcode, row);
                }
            }
        }
        return latestByStation;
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
