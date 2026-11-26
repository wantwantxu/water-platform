package com.bixww.stats.service;

import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.StationTypeRainfallQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.stats.dto.*;
import com.bixww.stats.query.AreaRainfallQuery;
import com.bixww.stats.vo.RainTotalVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @description 雨量统计Service
 * @author water-platform
 */
public interface RainfallStatsService {

     /**
      * 查询指定站点某天的日雨量
      * @param stcd 测站编码，可为空表示查询所有站
      * @param date 指定日期
      * @return 日雨量列表
      */
     List<StationDailyRainDto> getDailyRainByDate(String stcd, LocalDate date);
     /**
      * 查询指定时间段或默认日雨量
      * @param stcd 可选，单站站码
      * @param startDate yyyy-MM-dd HH:mm:ss 可选
      * @param endDate yyyy-MM-dd HH:mm:ss 可选
      * @return 每个站及其总雨量
      */
     List<StationDailyRainDto> getDailyRainByTimeRange(String stcd, LocalDateTime startDate, LocalDateTime endDate);

     List<HourDrpDto> getHourlyCumulative(RainfallDataQuery query);

     List<StationHourDrpDto> getHourlySumByIntervals(StationTimeSeriesQuery query);

     List<StationRainDto> getTopRainStations(TopRainStationQuery query);

     List<List<StationRainDto>> getRainByIntervals(TopRainStationQuery query);

     List<StationRainDto> listCumulativeRainByStation(StationTypeRainfallQuery query);
     /**
      * 获取降雨强度分布统计
      * @return 降雨强度分布列表
      */
     List<RainfallDistributionDTO> listRainfallDistribution();

     List<RainTotalVO> getBatchAccumulatedRainVO(List<String> stcds, LocalDateTime start, LocalDateTime end);

     /** 面雨量：dim=addvcd|rvnm|basin */
     List<AreaRainfallDto> listAreaRainfall(AreaRainfallQuery query);
}
