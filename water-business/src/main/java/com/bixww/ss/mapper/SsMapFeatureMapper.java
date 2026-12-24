package com.bixww.ss.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface SsMapFeatureMapper {

    List<Map<String, Object>> listScoped(@Param("layerCode") Integer layerCode,
                                         @Param("name") String name,
                                         @Param("addvcd") String addvcd,
                                         @Param("addvnm") String addvnm,
                                         @Param("addvcds") Collection<String> addvcds);

    List<String> listAddvcdByStcds(@Param("stcds") Collection<String> stcds);

    List<String> listParentAddvcds(@Param("addvcds") Collection<String> addvcds);
}
