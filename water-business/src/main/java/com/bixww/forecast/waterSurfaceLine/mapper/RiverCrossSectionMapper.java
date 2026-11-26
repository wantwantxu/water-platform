package com.bixww.forecast.waterSurfaceLine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.waterSurfaceLine.dto.CrossSection;
import com.bixww.forecast.waterSurfaceLine.model.RiverCrossSection;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

// 河道断面 Mapper
@Mapper
public interface RiverCrossSectionMapper extends BaseMapper<RiverCrossSection> {
    List<CrossSection> findByObjectsIdOrderByChainageAsc(String objectsId);

    Optional<CrossSection> findByChainage(String chainage);
}