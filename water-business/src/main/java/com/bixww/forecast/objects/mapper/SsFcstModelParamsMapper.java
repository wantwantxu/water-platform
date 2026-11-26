package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstModelParams;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstModelParamsMapper extends BaseMapper<SsFcstModelParams> {

    default List<SsFcstModelParams> list(Integer modelId) {
        QueryWrapperX<SsFcstModelParams> queryWrapperX = new QueryWrapperX<SsFcstModelParams>().eqIfPresent("model_id", modelId);;
        return selectList(queryWrapperX);
    }
}
