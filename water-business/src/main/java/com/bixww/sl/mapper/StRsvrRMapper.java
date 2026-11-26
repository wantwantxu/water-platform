package com.bixww.sl.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StRsvrR;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.time.LocalDateTime;
import java.util.List;

public interface StRsvrRMapper extends BaseMapper<StRsvrR> {

    default List<StRsvrR> list(StationTimeSeriesQuery query) {
        LocalDateTime startDate = query.getStartDate();
        LocalDateTime endDate = query.getEndDate();
        return selectList(new QueryWrapperX<StRsvrR>().inIfPresent("stcd", query.getStcdList()).between("tm",startDate, endDate));
    }
}
