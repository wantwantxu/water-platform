package com.bixww.stats.service;

import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;

import java.util.List;

/**
 * 水库统计 Service 接口
 *
 * @author water-platform
 * @date 2021-03-20
 */
public interface RsvrStatsService {

     /**
      * 超汛限水位水库
      */
     List<StRsvrRDto> listExceedFloodLimit(RsvrQueryParam param);

     /**
      * 超保证水位水库
      */
     List<StRsvrRDto> listExceedCheckLevel(RsvrQueryParam param);

     /**
      * 同时超保证或汛限（重点关注）
      */
     List<StRsvrRDto> listExceedAnyLimit(RsvrQueryParam param);

     /**
      * 最新总蓄水量（亿m³）
      */
     Double getLatestTotalStorage();
}
