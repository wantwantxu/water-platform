/*
package com.bixww.forecast.scheduler.job;

import com.bixww.forecast.pa.dto.PaCalcContext;
import com.bixww.forecast.pa.model.SsPaPartition;
import com.bixww.forecast.pa.model.SsPaPlanParams;
import com.bixww.forecast.pa.model.SsPaValue;
import com.bixww.forecast.pa.query.SsPaPlanParamsQuery;
import com.bixww.forecast.pa.service.*;
import com.bixww.sl.dto.StationDailyRainDto;
import com.bixww.sl.service.StPptnRService;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

*/
/**
 * 每天 8:30 计算 Pa 值任务
 *//*

@Component
@Slf4j
@EnableScheduling
public class PaValueCalcScheduler {

    @Autowired
    private SsPaValueService ssPaValueService;
    @Autowired
    private SsPaPlanParamsService ssPaPlanParamsService;

    @Autowired
    private PaCalcService paCalcService;

    @Autowired
    private StPptnRService stPptnRService;

    @Autowired
    private SsPaPartitionService ssPaPartitionService;

    @Autowired
    private SsPaPartitionResultService ssPaPartitionResultService;

    @Autowired
    private SsPaPlanResultService ssPaPlanResultService;

    // 启动后执行一次
    @EventListener(ApplicationReadyEvent.class)
    public void runAfterStartup() {
        System.out.println("系统启动完成，触发一次 Pa 计算");
        execute();
    }

    */
/**
     * 每天 08:30 执行一次，自动补算最近 30 天内缺失的日期
     *//*

    @Scheduled(cron = "0 30 8 * * ?")
    public void execute() {
        log.info("【Pa 计算任务】开始执行...");

        LocalDate endDate = LocalDate.now();                    // 包含今天
        LocalDate startDate = endDate.minusDays(30);            // 最多往前补 30 天，可自行调整

        // 1. 找出所有需要计算/补算的日期（核心！）
        List<LocalDate> missingDates = ssPaValueService.getMissingCalcDates(startDate, endDate);

        if (CollectionUtils.isEmpty(missingDates)) {
            log.info("无缺失日期，所有 Pa 已计算完成，今天不用干活啦");
            return;
        }

        log.info("检测到 {} 个日期需要计算/补算：{}", missingDates.size(), missingDates);

        // 2. 按日期顺序逐天计算（保证昨天算完今天才能算）
        for (LocalDate calcDate : missingDates) {
            try {
                calculatePaForSingleDay(calcDate);
                log.info("日期 {} Pa 计算完成", calcDate);
            } catch (Exception e) {
                log.error("日期 {} Pa 计算失败，将在下次任务自动重试", calcDate, e);
                // 不抛异常！不能因为某一天挂了影响其他日期
            }
        }

        log.info("【Pa 计算任务】全部完成，本次处理日期：{}", missingDates);
    }

    */
/**
     * 单日完整计算逻辑（测站 → 分区 → 方案）
     *//*

    @Transactional(rollbackFor = Exception.class)
    public void calculatePaForSingleDay(LocalDate calcDate) {
        // 1. 获取所有有效的方案参数（一个测站可能属于多个方案）
        List<SsPaPlanParams> planParamsList = ssPaPlanParamsService.list(new SsPaPlanParamsQuery());  // 去重

        if (CollectionUtils.isEmpty(planParamsList)) {
            log.warn("无 Pa 方案参数，跳过 {}", calcDate);
            return;
        }

        // ============ 2. 逐站计算并保存测站 Pa ============
        for (SsPaPlanParams params : planParamsList) {
            String stcd = params.getStcd();
            Integer planId = params.getPlanId();

            // 当天日雨量（08-08制）
            Double dailyRain = stPptnRService.getDailyRainByDate(stcd, calcDate)
                    .stream()
                    .findFirst()
                    .map(StationDailyRainDto::getRain)
                    .orElse(0.0);

            PaCalcContext ctx = new PaCalcContext();
            ctx.setStcd(stcd);
            ctx.setPlanId(planId);
            ctx.setCalcDate(DateUtils.format(calcDate));

            BigDecimal pa = paCalcService.calculatePaForDate(ctx, dailyRain);  // 直接传雨量更准

            // 保存测站 Pa（幂等插入，重复运行不会报错）
            SsPaValue ssPaValue = new SsPaValue();
            ssPaValue.setPlanId(planId);
            ssPaValue.setStcd(stcd);
            ssPaValue.setStnm(params.getStnm());
            ssPaValue.setCalcTime(DateUtils.format(calcDate));
            ssPaValue.setRainfall(dailyRain);
            ssPaValue.setPaValue(pa.setScale(2, RoundingMode.HALF_UP));

            ssPaValueService.saveOrUpdateBatch(Collections.singletonList(ssPaValue));
        }

        // ============ 3. 计算分区 Pa ============
        Set<Integer> planIds = planParamsList.stream().map(SsPaPlanParams::getPlanId).collect(Collectors.toSet());

        for (Integer planId : planIds) {
            List<SsPaPartition> partitions = ssPaPartitionService.listByPlanId(planId);

            for (SsPaPartition partition : partitions) {
                BigDecimal partitionPa = ssPaPartitionResultService.calculatePartitionPa(
                        planId, partition.getId(), calcDate, new BigDecimal(partition.getPartitionWeight()));

                ssPaPartitionResultService.savePartitionResult(planId, partition.getId(), calcDate, partitionPa);
            }

            // ============ 4. 计算方案总 Pa ============
            BigDecimal finalPa = ssPaPlanResultService.calculatePlanPa(planId, calcDate);
            ssPaPlanResultService.savePlanResult(planId, calcDate, finalPa);

            log.info("方案 {} 计算完成，日期={}，最终 Pa = {}", planId, calcDate, finalPa);
        }
    }
}
*/
