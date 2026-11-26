package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StRsvrfsrB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface StRsvrfsrBMapper extends BaseMapper<StRsvrfsrB> {
    default List<StRsvrfsrB> list(StationTimeSeriesQuery stationQuery){
        QueryWrapperX queryWrapperX = new QueryWrapperX<StRsvrfsrB>();
        queryWrapperX.inIfPresent("stcd", stationQuery.getStcdList());
        return selectList(queryWrapperX);
    }

    default StRsvrfsrB getOne(String stcd){

        QueryWrapperX queryWrapperX = new QueryWrapperX<StRsvrfsrB>();
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapperX.eqIfPresent("stcd", stcd);
        }
        return selectOne(queryWrapperX);
    }
}
