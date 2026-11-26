package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StRvfcchB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface StRvfcchBMapper extends BaseMapper<StRvfcchB> {
    default List<StRvfcchB> list(StationTimeSeriesQuery queryParam) {
        return selectList(new QueryWrapperX<StRvfcchB>().inIfPresent("stcd", queryParam.getStcdList()));
    }

    default StRvfcchB get(String stcd) {
        return selectOne(new QueryWrapperX<StRvfcchB>().eqIfPresent("stcd", stcd));
    }
}
