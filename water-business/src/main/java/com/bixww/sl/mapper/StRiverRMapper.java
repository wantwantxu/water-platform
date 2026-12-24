package com.bixww.sl.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StRiverR;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface StRiverRMapper extends BaseMapper<StRiverR> {

    default List<Map<String, Object>> listObservedFlow(String stcd, LocalDateTime start, LocalDateTime end) {
        return selectMaps(new QueryWrapper<StRiverR>()
                .select("tm", "q")
                .eq("stcd", stcd)
                .ge("tm", start)
                .lt("tm", end)
                .isNotNull("q")
                .orderByAsc("tm"));
    }

    default List<StRiverR> list(StationTimeSeriesQuery queryParam) {
        LocalDateTime startDate = queryParam.getStartDate();
        LocalDateTime endDate = queryParam.getEndDate();
        return selectList(new QueryWrapperX<StRiverR>().inIfPresent("stcdList",queryParam.getStcdList()).ge("tm",startDate).le("tm",endDate));
    }
}
