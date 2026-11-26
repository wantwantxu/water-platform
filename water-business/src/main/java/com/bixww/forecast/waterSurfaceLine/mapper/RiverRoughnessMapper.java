package com.bixww.forecast.waterSurfaceLine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.waterSurfaceLine.model.RiverRoughness;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


// 河道糙率 Mapper
@Mapper
public interface RiverRoughnessMapper extends BaseMapper<RiverRoughness> {
    List<RiverRoughness> findByChainage(String chainage);
}