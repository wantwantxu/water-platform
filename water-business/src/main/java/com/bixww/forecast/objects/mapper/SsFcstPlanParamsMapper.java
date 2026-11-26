package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstPlanParamsMapper extends BaseMapper<SsFcstPlanParams> {

    default List<SsFcstPlanParams> list(Integer planId, Integer modelId) {
        QueryWrapperX<SsFcstPlanParams> queryWrapperX = new QueryWrapperX<SsFcstPlanParams>().eqIfPresent("plan_id", planId).eq("model_id", modelId);
        return selectList(queryWrapperX);
    }
}