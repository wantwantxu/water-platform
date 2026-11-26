package com.bixww.sl.service;

import com.bixww.sl.dto.StRvfcchBDto;
import com.bixww.sl.query.StationTimeSeriesQuery;

import java.util.List;

/**
 * @description 降水量表Service
 * @author water-platform
 * @date 2021-03-20 10:09:17
 */
public interface StRvfcchBService {
     /**
      * 查询详情
      */
     StRvfcchBDto get(String stcd);
     /**
      * 条件查询
      */
     List<StRvfcchBDto> list(StationTimeSeriesQuery stationTimeSeriesQuery);

     /**
      * 创建
      */
     int insertStRvfcchB(StRvfcchBDto stRvfcchBDTO);

     /**
      * 删除关联
      */
     int delete(String stcd);

     /**
      * 修改
      */
     int update(StRvfcchBDto stRvfcchBDTO);

}
