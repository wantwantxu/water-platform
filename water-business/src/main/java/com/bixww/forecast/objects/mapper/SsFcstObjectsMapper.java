package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstObjectsMapper extends BaseMapper<SsFcstObjects> {

    default List<SsFcstObjects> list(String id) {
        QueryWrapperX<SsFcstObjects> queryWrapperX = new QueryWrapperX<SsFcstObjects>().eqIfPresent("id", id);
        return selectList(queryWrapperX);
    }
}