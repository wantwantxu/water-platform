package com.bixww.ss.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.dto.SsStationPushConfigDto;
import com.bixww.ss.model.SsStationPushConfig;
import com.bixww.ss.query.SsStationPushConfigQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsStationPushConfigDao {

    @DataScope
    List<SsStationPushConfigDto> list(@Param("queryParam") SsStationPushConfigQuery query);
    
    Integer insertAll(@Param("queryParam") List<SsStationPushConfig> list);
}
