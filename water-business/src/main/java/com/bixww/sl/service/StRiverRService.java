package com.bixww.sl.service;

import com.bixww.sl.dto.StRiverRDto;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.xcommon.vo.Page;

import java.util.List;

/**
 * 河道水情表 Service 接口
 * @author water-platform
 * @date 2021-03-20
 */
public interface StRiverRService {
     /**
      * 查询指定站点的历史水情数据
      *
      * @param param 查询参数，需包含站号列表或单站号，可指定开始时间和结束时间
      * @return 历史水情数据列表，如果无数据返回空列表
      */
     List<StRiverRDto> listHistoricalData(RiverQueryParam param);

     /**
      * 获取多站的最新水情数据
      *
      * @param param 查询参数，包含站号、时间范围等
      * @return 最新水情数据对象，如果无数据返回 null
      */
     List<StRiverRDto> listLatestWaterByStation(RiverQueryParam param);

     /**
      * 批量插入或更新水情数据
      * 对 PostgreSQL 支持 ON CONFLICT 更新
      *
      * @param list 水情数据列表
      * @return 成功插入或更新的记录数
      */
     int saveOrUpdateBatch(List<StRiverRDto> list);
}
