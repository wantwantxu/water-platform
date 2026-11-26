package com.bixww.forecast.api.dao;

import com.bixww.forecast.api.model.SsFcstPeakLagTime;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表数据库访问层
 * @date : 2025-9-1
 */
public interface SsFcstPeakLagTimeDao {
    List<SsFcstPeakLagTime> listByObjectsIdOrderByRAsc(@Param("objectsId") String objectsId);

    int insertBatch(@Param("objectsId") String objectsId, @Param("list") List<SsFcstPeakLagTime> list);
}