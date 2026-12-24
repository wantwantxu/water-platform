package com.bixww.forecast.singleforecast.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 单站预报多表查询 DAO（仅放跨表 SQL，简单单表读写走 mapper 包下的 MyBatis Plus Mapper）。
 */
@Mapper
public interface SingleForecastWorkflowDao {

    /**
     * 关联雨量表与河道水情表，查询同时段实测逐小时雨量与流量。
     */
    List<Map<String, Object>> listObservedRainFlow(@Param("stcd") String stcd,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end);
}
