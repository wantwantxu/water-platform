package com.bixww.forecast.api.dao;

import java.util.List;

import com.bixww.forecast.api.model.SsFcstUnitHydrograph;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

 /**
 * 单位线表;(ss_fcst_unit_hydrograph)表数据库访问层
 * @date : 2025-9-1
 */
@Mapper
public interface SsFcstUnitHydrographDao {
     int insertBatch(@Param("objectsId") String objectsId, @Param("list") List<SsFcstUnitHydrograph> list);

     List<Double> findByObjectsIdAndDeltaTOrderByStepNo(String objectsId, int deltaT);
}