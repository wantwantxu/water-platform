package com.bixww.forecast.pa.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.pa.model.SsPaPlanResult;
import com.bixww.forecast.pa.query.SsPaPlanResultQuery;
import com.bixww.xcommon.vo.Page;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SsPaPlanResultMapper extends BaseMapper<SsPaPlanResult> {
    default Page<SsPaPlanResult> list(Page page, SsPaPlanResultQuery query) {

        LambdaQueryWrapper<SsPaPlanResult> qw = new LambdaQueryWrapper<>();

        qw.eq(query.getPlanId() != null, SsPaPlanResult::getPlanId, query.getPlanId());
        qw.ge(query.getStartTime() != null, SsPaPlanResult::getCalcTime, query.getStartTime());
        qw.le(query.getEndTime() != null, SsPaPlanResult::getCalcTime, query.getEndTime());

        qw.orderByAsc(SsPaPlanResult::getCalcTime);

        return selectPage(page, qw);
    }

}