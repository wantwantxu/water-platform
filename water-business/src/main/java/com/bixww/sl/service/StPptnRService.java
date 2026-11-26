package com.bixww.sl.service;

import com.bixww.sl.dto.*;
import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.DailyRainRangeQuery;
import com.bixww.sl.query.CumulativeRainQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.stats.dto.StationRainDto;

import java.util.List;

/**
 * @description 降水量表 Service 接口
 * 提供降水量相关的增删改查、统计、报警等业务操作
 */
public interface StPptnRService {

    List<StPptnRDto> listHistoricalData(RainfallDataQuery param);

    int saveBatchRain(List<StPptnRDto> list);

    List<StationRainDto> listLatestInstantRain(StationTimeSeriesQuery query);

    List<StPptnRDto> getLatestRain(StationTimeSeriesQuery query);

    Integer countExceedingThreshold(TopRainStationQuery query);

    /** 时段内雨量 TOP N 站点（listTopRainStation / listTopBeyondStation 共用） */
    java.util.List<StPptnRDto> listTopRainStations(TopRainStationQuery query);

    List<StPptnRDto> listRainRecords(StationTimeSeriesQuery query);

    int insertRain(StPptnRDto dto);

    int deleteRain(StationTimeSeriesQuery query);

    int updateRain(StPptnRDto dto);

    int countRainRecords(StationTimeSeriesQuery query);

    DailyRainRangeResultDto listDailyRainByDateRange(DailyRainRangeQuery query);

    /**
     * 查询最近 N 小时累计雨量（按列返回）
     * 每行一个站，各小时窗口作为列
     * @param query 包含小时列表（如 [1,3,6]）及可选的站码/站类型过滤
     * @return 每站一行，rainByHour 的 key 为小时数、value 为累计雨量
     */
    List<CumulativeRainStationDto> getCumulativeRainByHours(CumulativeRainQuery query);
}
