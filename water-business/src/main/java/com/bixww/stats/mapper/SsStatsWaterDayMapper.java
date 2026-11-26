package com.bixww.stats.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.stats.model.SsStatsWaterDay;
import org.apache.ibatis.annotations.Mapper;
 /**
 * 日统计-河道水情;(ss_dayav_river)表数据库访问层
 * @author : http://www.yonsum.com
 * @date : 2025-12-19
 */
@Mapper
public interface SsStatsWaterDayMapper extends BaseMapper<SsStatsWaterDay> {
}