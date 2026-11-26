package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsGridset;
import com.bixww.ss.query.SsGridsetQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsGridsetMapper extends BaseMapper<SsGridset> {

    default List<SsGridset> list(SsGridsetQuery query) {
        String tm = query.getTm();
        Integer range = query.getRange();
        QueryWrapperX<SsGridset> queryWrapperX = new QueryWrapperX<SsGridset>().eqIfPresent("tm", tm).eqIfPresent("range", range);
        return selectList(queryWrapperX);
    }

    default Long count(SsGridsetQuery query) {
        String tm = query.getTm();
        Integer range = query.getRange();
        QueryWrapperX<SsGridset> queryWrapperX = new QueryWrapperX<SsGridset>().eqIfPresent("tm", tm).eqIfPresent("range", range);
        return selectCount(queryWrapperX);
    }

    default Long delete(String tm) {
        QueryWrapper<SsGridset> queryWrapperX = new QueryWrapperX<SsGridset>().lt("tm", tm);
        return selectCount(queryWrapperX);
    }
}
