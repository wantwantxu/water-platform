package com.bixww.forecast.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.api.model.SsFcstPeakLagTime;
import org.apache.ibatis.annotations.Mapper;


/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表数据库访问层
 * @date : 2025-9-1
 */
@Mapper
public interface SsFcstPeakLagTimeMapper extends BaseMapper<SsFcstPeakLagTime> {
}