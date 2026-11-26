package com.bixww.forecast.pa.service.impl;

import com.bixww.forecast.pa.dto.PaCalcContext;
import com.bixww.forecast.pa.dto.SsPaValueDTO;
import com.bixww.forecast.pa.service.*;
import com.bixww.sl.service.StPptnRService;
import com.bixww.stats.dto.StationDailyRainDto;
import com.bixww.stats.service.RainfallStatsService;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
public class PaCalcServiceImpl implements PaCalcService {

    @Autowired
    private SsPaValueService ssPaValueService;

    @Autowired
    private StPptnRService stPptnRService;

    @Autowired
    private RainfallStatsService rainfallStatsService;

    @Autowired
    private SsPaPlanParamsService ssPaPlanParamsService;
    @Autowired
    private SsPaStationParamsService ssPaStationParamsService;


    /**
     * 根据指定日期重新计算 Pa 值，并可修改日雨量。
     * 修改后会同步更新该日期之后所有已计算的 Pa。
     *
     * @param ctx 计算上下文，包含 stcd、planId 等
     * @param targetDate 指定日期
     * @param modifiedRain 日雨量，如果为 null，则使用原始降雨量
     */
    public void recalcPaFromDate(PaCalcContext ctx, LocalDate targetDate, Double modifiedRain) {
        List<SsPaValueDTO> paList = ssPaValueService.listPaAfter(ctx.getPlanId(), ctx.getStcd(), targetDate);

        for (int i = 0; i < paList.size(); i++) {
            SsPaValueDTO paDto = paList.get(i);

            // 如果是 targetDate 当天，使用 modifiedRain
            Double rain = DateUtils.toLocalDate(paDto.getCreateTime()).isEqual(targetDate) ? modifiedRain : null;

            ctx.setCalcDate(paDto.getCalcTime());
            BigDecimal paValue = calculatePaForDate(ctx, rain);
            paDto.setPaValue(paValue);
            if (rain != null) paDto.setRainfall(rain);

            ssPaValueService.update(paDto);
        }
    }


    /**
     * 计算指定日期的 Pa 值（产流前土壤含水量）
     * 逻辑：
     *   1. 如果昨天的 Pa 为空 → 则认定为第一次计算，返回初始 Pa（最大蓄水量的一半）
     *   2. 否则：Pa_today = (Pa_yesterday + Rain_today) × K
     */
    public BigDecimal calculatePaForDate(PaCalcContext ctx, Double overrideRain) {
        // 1. 上下文为空，直接返回 0
        if (ctx == null) {
            return BigDecimal.ZERO;
        }

        String stcd = ctx.getStcd();
        Integer planId = ctx.getPlanId();
        String calcDate = ctx.getCalcDate();

        // 2. 必填参数校验（防止后面一堆 NPE）
        if (stcd == null || planId == null || StringUtils.isBlank(calcDate)) {
            log.warn("calculatePaForDate 参数不完整, stcd={}, planId={}, calcDate={}", stcd, planId, calcDate);
            return BigDecimal.ZERO;
        }

        try {
            LocalDate targetDate = DateUtils.parseToLocalDate(calcDate);
            if (targetDate == null) {
                log.warn("日期解析失败: {}", calcDate);
                return BigDecimal.ZERO;
            }
            LocalDate prevDate = targetDate.minusDays(1);

            // 3. 获取 K 值（月系数） - 必须有
            BigDecimal monthlyK = ssPaPlanParamsService.getKValue(planId, stcd);
            if (monthlyK == null || monthlyK.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("测站 {} 在方案 {} 中未配置有效的 K 值", stcd, planId);
                return BigDecimal.ZERO;
            }

            // 4. 获取最大蓄水量 W（用于计算初始 Pa）
            BigDecimal maxValue = ssPaStationParamsService.getMaxValueByStcd(stcd);
            if (maxValue == null || maxValue.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("测站 {} 未配置有效的最大蓄水量 Wm", stcd);
                return BigDecimal.ZERO;
            }
            BigDecimal initialPa = maxValue.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

            // 5. 获取前一天的 Pa 值
            BigDecimal yesterdayPa = initialPa; // 默认用初始值
            SsPaValueDTO prevPaDto = ssPaValueService.getPaValue(planId, stcd, prevDate);
            if (prevPaDto != null && prevPaDto.getPaValue() != null) {
                yesterdayPa = prevPaDto.getPaValue();
            }

            // 6. 获取当天日雨量（支持手动覆盖）
            double rain = overrideRain != null ? overrideRain : 0.0;
            if (overrideRain == null) {
                List<StationDailyRainDto> rainList = rainfallStatsService.getDailyRainByDate(stcd, targetDate);
                if (rainList != null && !rainList.isEmpty() && rainList.get(0).getDailyRain() != null) {
                    rain = rainList.get(0).getDailyRain();
                }
            }
            BigDecimal dailyRainBd = BigDecimal.valueOf(rain);

            // 7. 核心公式计算：Pa_today = (Pa_yesterday + Rain) × K
            BigDecimal todayPa = yesterdayPa.add(dailyRainBd).multiply(monthlyK);

            // 8. 保留 2 位小数，四舍五入
            return todayPa.setScale(2, RoundingMode.HALF_UP);

        } catch (Exception e) {
            log.error("计算 Pa 值异常, stcd={}, planId={}, calcDate={}", stcd, planId, calcDate, e);
            return BigDecimal.ZERO; // 异常也别让调用方炸，降级返回 0
        }
    }

}
