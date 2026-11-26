package com.bixww.forecast.cascade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.cascade.model.SsFcstReachRel;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstReachRelMapper extends BaseMapper<SsFcstReachRel> {

    default List<SsFcstReachRel> list() {
        QueryWrapperX<SsFcstReachRel> queryWrapperX = new QueryWrapperX<>();
        return selectList(queryWrapperX);
    }
}