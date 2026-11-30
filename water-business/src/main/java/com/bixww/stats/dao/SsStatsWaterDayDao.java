package com.bixww.stats.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.stats.model.SsStatsWaterDay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
* 日统计-河道水情;(ss_dayav_river)表数据库访问层
* @author : http://www.yonsum.com
* @date : 2025-12-19
*/
@Mapper
public interface SsStatsWaterDayDao extends BaseMapper<SsStatsWaterDay> {
   /**
    * 查询指定测站、指定年份的全年日统计数据
    * @param stcd       测站编码
    * @param startTime  开始时间
    * @param startTime  结束时间
    * @return 按日期排序的列表
    */
   @DataScope
   List<SsStatsWaterDay> listYearlyData(@Param("stcd") String stcd,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);
}