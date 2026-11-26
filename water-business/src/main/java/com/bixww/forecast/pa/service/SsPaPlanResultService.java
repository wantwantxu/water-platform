package com.bixww.forecast.pa.service;

import com.bixww.forecast.pa.model.SsPaPlanResult;
import com.bixww.forecast.pa.query.SsPaPlanResultQuery;
import com.bixww.xcommon.vo.Page;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface SsPaPlanResultService {

    Page<SsPaPlanResult> listPage(SsPaPlanResultQuery query);

    BigDecimal calculatePlanPa(Integer planId, LocalDate calcDate);

    void savePlanResult(Integer planId, LocalDate calcDate, BigDecimal value);

}
