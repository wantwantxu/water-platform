package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StRsvrfcchB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;


/**
 * (StRsvrfcchB)表数据库访问层
 *
 * @author makejava
 * @since 2022-12-27 19:26:00
 */
public interface StRsvrfcchBMapper extends BaseMapper<StRsvrfcchB> {


    default List<StRsvrfcchB> list(StationTimeSeriesQuery stationQuery){
        QueryWrapperX queryWrapperX = new QueryWrapperX<StRsvrfcchB>();
        queryWrapperX.inIfPresent("stcd", stationQuery.getStcdList());
        return selectList(queryWrapperX);
    }

    default StRsvrfcchB getOne(String stcd){
        QueryWrapperX queryWrapperX = new QueryWrapperX<StRsvrfcchB>();
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapperX.eqIfPresent("stcd", stcd);
        }
        return selectOne(queryWrapperX);
    }
}

