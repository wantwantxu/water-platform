package com.bixww.stats.schedule;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bixww.sl.dao.StRiverRDao;
import com.bixww.sl.dao.StRsvrRDao;
import com.bixww.sl.mapper.StRiverRMapper;
import com.bixww.sl.mapper.StRsvrRMapper;
import com.bixww.sl.model.StRiverR;
import com.bixww.sl.model.StRsvrR;
import com.bixww.stats.model.SsStatsWaterDay;
import com.bixww.stats.service.SsStatsWaterDayService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DailyStatsScheduleService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DailyStatsScheduleService.class);
    @Value("${platform.jobs.daily-stats.enabled:false}")
    private boolean enabled;
    @Resource
    private SsStatsWaterDayService ssDayavRiverService;
    @Resource
    private StRiverRMapper stRiverRMapper;
    @Resource
    private StRiverRDao stRiverRDao;
    @Resource
    private StRsvrRMapper stRsvrRMapper;
    @Resource
    private StRsvrRDao stRsvrRDao;

    /**
     * 每天凌晨1点执行，计算最近几天（防漏）的日平均水位/流量
     * 支持防漏逻辑：检查最近3天，补算缺失或空数据
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void calcDailyAverage() {
        if (!enabled) {
            return;
        }
        int daysToCheck = 3;  // 检查最近3天，防漏

        log.info("开始计算最近 {} 天的日平均水位/流量，防漏逻辑启用", daysToCheck);

        int insertCount = fillMissingByRecentDays(daysToCheck);
        log.info("最近 {} 天日平均补算完成，新增 {} 条记录", daysToCheck, insertCount);
    }

    /**
     * 手动补全最近一年（365天）的日平均水位/流量
     */
    public int backfillOneYear() {
        int daysToCheck = 365;
        log.info("开始手动补全最近 {} 天的日平均水位/流量", daysToCheck);
        int insertCount = fillMissingByRecentDays(daysToCheck);
        log.info("最近 {} 天补全完成，新增 {} 条记录", daysToCheck, insertCount);
        return insertCount;
    }

    private int fillMissingByRecentDays(int daysToCheck) {
        LocalDate today = LocalDate.now();
        int insertCount = 0;

        for (int i = 1; i <= daysToCheck; i++) {
            LocalDate targetDate = today.minusDays(i);
            // 计算当天的时间范围
            LocalDateTime startOfDay = targetDate.atStartOfDay();
            LocalDateTime endOfDay = targetDate.plusDays(1).atStartOfDay();
            // 获取该天所有有数据的测站（河道 + 水库）
            Set<String> stcdSet = new LinkedHashSet<>();
            List<String> riverStcdList = stRiverRDao.listStcdByDate(startOfDay, endOfDay);
            if (riverStcdList != null && !riverStcdList.isEmpty()) {
                stcdSet.addAll(riverStcdList);
            }
            List<String> rsvrStcdList = stRsvrRDao.listStcdByDate(startOfDay, endOfDay);
            if (rsvrStcdList != null && !rsvrStcdList.isEmpty()) {
                stcdSet.addAll(rsvrStcdList);
            }
            if (stcdSet.isEmpty()) {
                continue;
            }

            for (String stcd : stcdSet) {
                // 检查是否已存在记录
                boolean exists = ssDayavRiverService.exists(Wrappers.<SsStatsWaterDay>lambdaQuery()
                        .eq(SsStatsWaterDay::getStcd, stcd)
                        .eq(SsStatsWaterDay::getTm, targetDate));

                if (exists) {
                    continue;  // 已存在，跳过防漏
                }

                // 计算并保存
                SsStatsWaterDay dayav = calcOneDay(stcd, targetDate);
                if (dayav != null) {
                    ssDayavRiverService.insert(dayav);
                    insertCount++;
                    log.info("防漏补算: 测站 {} {} 日平均已插入", stcd, targetDate);
                } else {
                    // 无数据时，也插入空记录（保障每天都有数据）
                    dayav = new SsStatsWaterDay();
                    dayav.setStcd(stcd);
                    dayav.setTm(targetDate);
                    dayav.setAvgZ(null);  // 或 BigDecimal.ZERO，根据需求
                    dayav.setMaxZ(null);
                    dayav.setMinZ(null);
                    dayav.setAvgQ(null);
                    ssDayavRiverService.insert(dayav);
                    insertCount++;
                    log.info("防漏补空: 测站 {} {} 无数据，插入空记录", stcd, targetDate);
                }
            }
        }
        return insertCount;
    }

    /**
     * 计算单天日统计（水位/流量平均、最高、最低）
     */
    private SsStatsWaterDay calcOneDay(String stcd, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<StRiverR> riverRecords = stRiverRMapper.selectList(Wrappers.<StRiverR>lambdaQuery()
                .eq(StRiverR::getStcd, stcd)
                .ge(StRiverR::getTm, start)
                .lt(StRiverR::getTm, end));

        List<StRsvrR> rsvrRecords = stRsvrRMapper.selectList(Wrappers.<StRsvrR>lambdaQuery()
                .eq(StRsvrR::getStcd, stcd)
                .ge(StRsvrR::getTm, start)
                .lt(StRsvrR::getTm, end));

        if (riverRecords.isEmpty() && rsvrRecords.isEmpty()) return null;

        SsStatsWaterDay dayav = new SsStatsWaterDay();
        dayav.setStcd(stcd);
        dayav.setTm(date);

        // 水位统计
        List<BigDecimal> zList = new ArrayList<>();
        zList.addAll(riverRecords.stream().map(StRiverR::getZ).filter(Objects::nonNull).collect(Collectors.toList()));
        zList.addAll(rsvrRecords.stream().map(StRsvrR::getRz).filter(Objects::nonNull).collect(Collectors.toList()));
        if (!zList.isEmpty()) {
            dayav.setAvgZ(avg(zList));
            dayav.setMaxZ(max(zList));
            dayav.setMinZ(min(zList));
        }

        // 流量统计：河道 q + 水库 otq（出库流量）
        List<BigDecimal> qList = new ArrayList<>();
        qList.addAll(riverRecords.stream().map(StRiverR::getQ).filter(Objects::nonNull).collect(Collectors.toList()));
        qList.addAll(rsvrRecords.stream().map(StRsvrR::getOtq).filter(Objects::nonNull).collect(Collectors.toList()));
        if (!qList.isEmpty()) {
            dayav.setAvgQ(avg(qList));
        }
        return dayav;
    }

    private BigDecimal avg(List<BigDecimal> list) {
        if (list.isEmpty()) return null;
        return list.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(list.size()), 3, RoundingMode.HALF_UP);
    }

    private BigDecimal max(List<BigDecimal> list) {
        return list.stream().max(BigDecimal::compareTo).orElse(null);
    }

    private BigDecimal min(List<BigDecimal> list) {
        return list.stream().min(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 处理监测数据补发的情况：重新计算指定日期的日平均
     * （可作为监听器或手动触发方法，当原始数据更新时调用）
     */
    public void recalcOnDataRepost(String stcd, LocalDate date) {
        log.info("检测到补发数据，重新计算测站 {} {} 的日平均", stcd, date);

        SsStatsWaterDay dayav = calcOneDay(stcd, date);

        if (dayav == null) {
            // 无数据，删除原有记录或插入空记录
            ssDayavRiverService.remove(Wrappers.<SsStatsWaterDay>lambdaQuery()
                    .eq(SsStatsWaterDay::getStcd, stcd)
                    .eq(SsStatsWaterDay::getTm, date));
            log.info("补发后无数据，删除测站 {} {} 日记录", stcd, date);
            return;
        }
        ssDayavRiverService.saveOrUpdate(dayav, Wrappers.<SsStatsWaterDay>lambdaQuery()
                .eq(SsStatsWaterDay::getStcd, stcd)
                .eq(SsStatsWaterDay::getTm, date));
        log.info("补发数据处理完成，更新测站 {} {} 日平均", stcd, date);
    }
}