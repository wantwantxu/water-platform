package com.bixww.stats.service;

import com.bixww.sl.dto.RiverStationAlertDto;
import com.bixww.sl.query.RiverQueryParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 河道水情统计 Service 接口
 *
 * @author water-platform
 * @date 2021-03-20
 */
public interface RiverStatsService {

     /**
      * 获取水位超过警戒水位的站点信息
      *
      * @param param 查询参数，可指定时间范围、站号或站类型
      * @return 超警戒水位站点列表
      */
     List<RiverStationAlertDto> listExceedWarning(RiverQueryParam param);

     /**
      * 获取水位超过保证水位的站点信息
      *
      * @param param 查询参数，可指定时间范围、站号或站类型
      * @return 超保证水位站点列表
      */
     List<RiverStationAlertDto> listExceedGuarantee(RiverQueryParam param);

     /**
      * 获取指定站的最小水位
      *
      * @param param 查询参数，需包含站号，可指定时间范围
      * @return 最小水位值，如果无数据返回 null
      */
     BigDecimal getMinZ(RiverQueryParam param);

     /**
      * 获取指定站的最大水位
      *
      * @param param 查询参数，需包含站号，可指定时间范围
      * @return 最大水位值，如果无数据返回 null
      */
     BigDecimal getMaxZ(RiverQueryParam param);
}
