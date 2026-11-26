package com.bixww.sl.service;

import com.bixww.sl.dto.LatestRsvrDto;
import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;

import java.util.List;

/**
 * @description 水库水情表Service
 * @author water-platform
 * @date 2021-03-20 10:10:57
 */
public interface StRsvrRService{
     /**
      * 查询指定站点的历史水情数据
      *
      * @param param 查询参数，需包含站号列表或单站号，可指定开始时间和结束时间
      * @return 历史水情数据列表，如果无数据返回空列表
      */
     List<StRsvrRDto> listHistoricalData(RsvrQueryParam param);

     List<LatestRsvrDto> getLatestByStation(RsvrQueryParam param);

     /**
      * 获取指定站点的最新出库流量 (基流)
      * @param stcd 测站编码
      * @return 最新数据
      */
     LatestRsvrDto getLatestByStcd(String stcd);
}
