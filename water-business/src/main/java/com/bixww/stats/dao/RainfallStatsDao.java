package com.bixww.stats.dao;

import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.StationTypeRainfallQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.stats.dto.AreaRainfallDto;
import com.bixww.stats.dto.HourDrpDto;
import com.bixww.stats.dto.StationDailyRainDto;
import com.bixww.stats.dto.StationHourDrpDto;
import com.bixww.stats.dto.StationRainDto;
import com.bixww.stats.query.AreaRainfallQuery;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RainfallStatsDao {

    /**
     * 查询指定时间段或默认日雨量
     * @param stcd 可选，单站站码
     * @param startTime yyyy-MM-dd HH:mm:ss 可选
     * @param endTime yyyy-MM-dd HH:mm:ss 可选
     * @return 每个站及其总雨量
     */
    @DataScope
    List<StationDailyRainDto> getDailyRainByTimeRange(@Param("stcd") String stcd, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);


    @DataScope
    List<HourDrpDto> listHourlyCumulativeByStation(RainfallDataQuery query);

    @DataScope
    List<StationRainDto> listCumulativeRainByStation(StationTypeRainfallQuery query);



    @DataScope
    List<StationHourDrpDto> listHourlySumByStationForIntervals(StationTimeSeriesQuery query);

    @DataScope
    List<StationRainDto> listTopRainStations(TopRainStationQuery query);

    @DataScope
    List<List<StationRainDto>> listRainByStationAndIntervals(TopRainStationQuery query);

    /** 按行政区平均面雨量 */
    @DataScope(tableAlias = "sr")
    List<AreaRainfallDto> listAreaRainByAddvcd(AreaRainfallQuery query);

    /** 按河流平均面雨量 */
    @DataScope(tableAlias = "sr")
    List<AreaRainfallDto> listAreaRainByRvnm(AreaRainfallQuery query);

    /** 按流域权重面雨量 */
    @DataScope(tableAlias = "sr")
    List<AreaRainfallDto> listAreaRainByBasin(AreaRainfallQuery query);

}
