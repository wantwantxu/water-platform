package com.bixww.ss.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.dto.SsDangerAreaInfoDto;
import com.bixww.ss.dto.SsDangerAreaInfoExportDto;
import com.bixww.ss.dto.SsDangerAreaInfoReturnDto;
import com.bixww.ss.model.SsDangerAreaInfo;
import com.bixww.ss.query.StQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsDangerAreaInfoDao {
    @DataScope(stationField = "stcd")
    List<SsDangerAreaInfoDto> list(@Param("queryParam")StQuery query);


    Long insertReturnId(SsDangerAreaInfo SsDangerAreaInfo);

    String getId();

    List<SsDangerAreaInfoExportDto> listDataName();

    // 带id
    @DataScope(stationField = "stcd")
    List<SsDangerAreaInfoExportDto> listData(@Param("queryParam")StQuery query);

    // 不带id
    @DataScope(stationField = "stcd")
    List<SsDangerAreaInfoReturnDto> listDataId(@Param("queryParam")StQuery query);
}
