package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstObjectsBoundaryMapper extends BaseMapper<SsFcstObjectsBoundary> {

    default List<SsFcstObjectsBoundary> list(String id) {
        QueryWrapperX<SsFcstObjectsBoundary> queryWrapperX = new QueryWrapperX<SsFcstObjectsBoundary>().eqIfPresent("objects_id", id);
        return selectList(queryWrapperX);
    }
}
