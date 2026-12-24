package com.bixww.hydrolink.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface HydrolinkMapLayerDao {

    List<Map<String, Object>> listDangerAreas();

    List<Map<String, Object>> listIslands();

    List<Map<String, Object>> listBasins();

    List<Map<String, Object>> listWarnInfo(@Param("stcds") Collection<String> stcds);

    List<Map<String, Object>> listRainStations(@Param("stcds") Collection<String> stcds);

    List<Map<String, Object>> listWaterStations(@Param("stcds") Collection<String> stcds);
}
