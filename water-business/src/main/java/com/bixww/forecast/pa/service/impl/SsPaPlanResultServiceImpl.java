package com.bixww.forecast.pa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.forecast.pa.model.SsPaPlanResult;
import com.bixww.forecast.pa.model.SsPaPartitionResult;
import com.bixww.forecast.pa.query.SsPaPlanResultQuery;
import com.bixww.forecast.pa.service.SsPaPlanResultService;
import com.bixww.forecast.pa.mapper.SsPaPartitionResultMapper;
import com.bixww.forecast.pa.mapper.SsPaPlanResultMapper;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.vo.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class SsPaPlanResultServiceImpl implements SsPaPlanResultService {

    @Autowired
    private SsPaPartitionResultMapper partitionResultMapper;

    @Autowired
    private SsPaPlanResultMapper planResultMapper;


    @Override
    public Page<SsPaPlanResult> listPage(SsPaPlanResultQuery query) {
        Page<?> page = new Page<>(query.getPageNo(), query.getPageSize());
        return planResultMapper.list(page, query);
    }

    /**
     * 方案 PA = Σ(所有分区 PA)
     */
    @Override
    public BigDecimal calculatePlanPa(Integer planId, LocalDate calcDate) {

        List<SsPaPartitionResult> partitionResults =
                partitionResultMapper.selectList(
                        new LambdaQueryWrapper<SsPaPartitionResult>()
                                .eq(SsPaPartitionResult::getPlanId, planId)
                                .eq(SsPaPartitionResult::getCalcDate, calcDate)
                );

        if (partitionResults == null || partitionResults.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal sum = BigDecimal.ZERO;
        for (SsPaPartitionResult pr : partitionResults) {
            if (pr.getPartitionPa() != null) {
                sum = sum.add(pr.getPartitionPa());
            }
        }

        return sum;
    }


    /**
     * 保存方案 PA 结果
     */
    @Override
    public void savePlanResult(Integer planId, LocalDate calcDate, BigDecimal value) {

        SsPaPlanResult result = new SsPaPlanResult();
        result.setPlanId(planId);
        result.setCalcTime(DateUtils.format(calcDate));
        result.setFinalPa(value);

        planResultMapper.insert(result);
    }
}
