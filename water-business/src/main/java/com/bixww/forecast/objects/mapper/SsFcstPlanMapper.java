package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstPlanMapper extends BaseMapper<SsFcstPlan> {

    default List<SsFcstPlan> list(String objectsId) {
        QueryWrapperX<SsFcstPlan> queryWrapperX = new QueryWrapperX<SsFcstPlan>().eqIfPresent("objects_id", objectsId);
        return selectList(queryWrapperX);
    }
}