package com.bixww.auth.sys.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysPortalMapper {

    List<Map<String, Object>> selectPortalConfigs(@Param("systemCode") String systemCode);

    List<Map<String, Object>> selectBaseLayers(@Param("sysId") String sysId);

    List<Map<String, Object>> selectMapLayers();
}
