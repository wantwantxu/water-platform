package com.bixww.sl.dao;

import com.bixww.sl.dto.*;
import com.bixww.sl.query.*;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.stats.dto.StationRainDto;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

// 实时
public interface StPptnRDao {
    /**
     * 查询历史雨情数据
     */
    @DataScope
    List<StPptnRDto> listHistoricalData(RainfallDataQuery query);

    int insertBatch(List<StPptnRDto> list);

    @DataScope(tableAlias = "a")
    List<StationRainDto> listLatestInstantRain(StationTimeSeriesQuery query);

    @DataScope(tableAlias = "s")
    List<StPptnRDto> listLatestRainByStation(StationTimeSeriesQuery query);
    @DataScope
    Integer countStationsExceedingThreshold(TopRainStationQuery query);

    /** 时段内雨量 TOP N 站点（超阈值/排行共用，按 drp 降序） */
    @DataScope(tableAlias = "p")
    List<StPptnRDto> listTopRainStations(TopRainStationQuery query);

    @DataScope
    List<StPptnRDto> list(StationTimeSeriesQuery query);

    int insertStPptnR(StPptnRDto dto);

    int deleteByQuery(StationTimeSeriesQuery query);

    int updateRainRecord(StPptnRDto dto);

    @DataScope
    int countByQuery(StationTimeSeriesQuery query);

    @DataScope(tableAlias = "st")
    List<DailyRainPointDto> listDailyRainByDateRange(@Param("startTime") LocalDateTime startTime,
                                                     @Param("endTime") LocalDateTime endTime,
                                                     @Param("stnm") String stnm);

    /**
     * 查询最近 N 小时累计雨量，支持动态指定多小时窗口（如 1,3,6,9,12,24）
     * 每条结果为一个 (stcd, hours, cumulativeRain) 三元组
     */
    @DataScope(tableAlias = "s")
    List<CumulativeRainDto> getCumulativeRainByHours(CumulativeRainQuery query);
}