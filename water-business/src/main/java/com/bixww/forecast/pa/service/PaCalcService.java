package com.bixww.forecast.pa.service;

import com.bixww.forecast.pa.dto.PaCalcContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

public interface PaCalcService {

    /**
     * 根据指定日期重新计算 Pa 值，并可修改日雨量。
     * 修改后会同步更新该日期之后所有已计算的 Pa。
     *
     * @param ctx 计算上下文，包含 stcd、planId 等
     * @param targetDate 指定日期
     * @param modifiedRain 日雨量，如果为 null，则使用原始降雨量
     */
    void recalcPaFromDate(PaCalcContext ctx, LocalDate targetDate, Double modifiedRain);

    /**
     * 计算当天 Pa 值
     * 逻辑：
     *  1. 如果昨天的pa为空则认定是第一次计算，返回初始 Pa；
     *  2. 否则使用前一日 Pa 与当日雨量计算： Pa_today = (Pa_yesterday + Rain) * K
     */
    BigDecimal calculatePaForDate(PaCalcContext ctx, Double overrideRain);
}
