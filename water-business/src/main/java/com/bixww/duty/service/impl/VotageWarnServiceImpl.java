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
 * 电压预警检测服务（替代 Spark 版本）
 * 使用 MyBatis 原生 SQL 替代 Spark DataFrame 操作
 */
@Component
public class VotageWarnServiceImpl extends WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(VotageWarnServiceImpl.class);

    @Autowired
    private SsConfigWarnService ssConfigWarnService;
    @Autowired
    private WarnDetectMapper warnDetectMapper;

    @Override
    protected List<SsWarnLog> detect() {
        try {
            logger.info("开始执行水文电压综合监测...");

            // 1. 获取电压配置
            List<String> configTypes = Arrays.asList(WarnType.Type.LOW_VOLTAGE.getCode());
            List<SsConfigWarn> configList = ssConfigWarnService.list(configTypes);

            if (configList.isEmpty()) {
                logger.warn("未找到监测配置");
                return Collections.emptyList();
            }

            List<SsConfigWarn> voltageConfigs = configList.stream()
                    .filter(c -> WarnType.Type.LOW_VOLTAGE.getCode().equals(c.getWarnType()))
                    .collect(Collectors.toList());

            // 2. 执行检测
            List<SsWarnLog> warnList = new ArrayList<>();
            if (!voltageConfigs.isEmpty()) {
                warnList.addAll(checkVoltageAlert(voltageConfigs));
            }

            return warnList;

        } catch (Exception e) {
            logger.error("水文电压综合监测异常", e);
            return Collections.emptyList();
        } finally {
            logger.info("水文电压综合监测执行完成");
        }
    }

    private List<SsWarnLog> checkVoltageAlert(List<SsConfigWarn> configs) {
        try {
            logger.info("开始电压阈值检测...");

            // 1. 构建配置映射：stcd -> 低电压阈值（thresholdMax；兼容旧数据 thresholdMin）
            Map<String, BigDecimal> configMap = new HashMap<>();
            for (SsConfigWarn c : configs) {
                if (c.getStcd() == null) {
                    continue;
                }
                BigDecimal thr = ThresholdFields.resolveUnderLimit(c);
                if (thr != null) {
                    configMap.put(c.getStcd(), thr);
                }
            }
            if (configMap.isEmpty()) {
                logger.info("无有效电压阈值配置，跳过检测");
                return Collections.emptyList();
            }
            Map<String, String> stnmByStcd = configs.stream()
                    .filter(c -> c.getStcd() != null && c.getStnm() != null)
                    .collect(Collectors.toMap(
                            SsConfigWarn::getStcd,
                            SsConfigWarn::getStnm,
                            (a, b) -> a));

            // 2. 只查已配置站点最近1小时电池电压（避免全表扫描超时）
            LocalDateTime since = LocalDateTime.now().minusHours(1);
            List<Map<String, Object>> voltageData =
                    warnDetectMapper.findRecentVoltageData(new ArrayList<>(configMap.keySet()), since);
            if (voltageData.isEmpty()) {
                logger.info("无电压数据，跳过检测");
                return Collections.emptyList();
            }

            // 3. 检测异常电压
            List<SsWarnLog> warnList = new ArrayList<>();
            for (Map<String, Object> row : voltageData) {
                String stcd = (String) row.get("stcd");
                BigDecimal thresholdMax = configMap.get(stcd);
                if (thresholdMax == null) continue;

                BigDecimal voltage = toBigDecimal(row.get("voltage"));
                // 偏低约定：voltage < thresholdMax
                if (voltage != null && voltage.compareTo(thresholdMax) < 0) {
                    SsWarnLog warn = new SsWarnLog();
                    warn.setStcd(stcd);
                    warn.setStnm(stnmByStcd.get(stcd));
                    warn.setTm(toLocalDateTime(row.get("tm")));
                    warn.setWarnType(WarnType.Type.LOW_VOLTAGE.getCode());
                    warn.setTriggerValue(voltage);
                    warn.setThresholdValue(thresholdMax);
                    warn.setSendStatus(HandleStatusEnum.PENDING.getCode());
                    warn.setHandleStatus(HandleStatusEnum.PENDING.getCode());
                    warn.setUnit("V");
                    warnList.add(warn);
                }
            }

            logger.info("电压阈值检测到 {} 条告警", warnList.size());
            return warnList;

        } catch (Exception e) {
            logger.error("电压阈值检测异常", e);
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
