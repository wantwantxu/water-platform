package com.bixww.forecast.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.api.model.SsFcstUnitHydrograph;
import org.apache.ibatis.annotations.Mapper;

/**
* 单位线表;(ss_fcst_unit_hydrograph)表数据库访问层
* @date : 2025-9-1
*/
@Mapper
public interface SsFcstUnitHydrographMapper extends BaseMapper<SsFcstUnitHydrograph> {
}