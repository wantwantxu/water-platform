package com.bixww.forecast.waterSurfaceLine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.waterSurfaceLine.model.WaterSurfaceLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 水面线结果 Mapper
@Mapper
public interface WaterSurfaceLineMapper extends BaseMapper<WaterSurfaceLine> {
    List<WaterSurfaceLine> selectByObjectsId(@Param("objectsId") String objectsId);
}