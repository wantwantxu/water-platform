package com.bixww.sl.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StRiverR;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.time.LocalDateTime;
import java.util.List;

public interface StRiverRMapper extends BaseMapper<StRiverR> {
    default List<StRiverR> list(StationTimeSeriesQuery queryParam) {
        LocalDateTime startDate = queryParam.getStartDate();
        LocalDateTime endDate = queryParam.getEndDate();
        return selectList(new QueryWrapperX<StRiverR>().inIfPresent("stcdList",queryParam.getStcdList()).ge("tm",startDate).le("tm",endDate));
    }
}
