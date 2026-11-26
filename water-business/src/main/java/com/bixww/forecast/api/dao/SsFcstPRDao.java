package com.bixww.forecast.api.dao;

import com.bixww.forecast.api.model.SsFcstPR;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表数据库访问层
 * @date : 2025-9-1
 */
public interface SsFcstPRDao {
    List<SsFcstPR> listByObjectsId(@Param("objectsId") String objectsId);
    int insertBatch(@Param("list") List<SsFcstPR> list);
    List<SsFcstPR> findByObjectsIdOrderByPaAscPAsc(String objectsId);
}