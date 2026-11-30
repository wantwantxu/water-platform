package com.bixww.sl.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.dto.StSoilRDto;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.StSoilRQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StSoilRDao {
     @DataScope(tableAlias = "c")
     StSoilRDto getNew(@Param("queryParam") StSoilRQuery query);

     @DataScope(tableAlias = "c")
     List<StSoilRDto> listNew(@Param("queryParam") StSoilRQuery query);

     @DataScope(tableAlias = "stbprp")
     List<StSoilRDto> list(@Param("queryParam") StSoilRQuery query);

     @DataScope(tableAlias = "sb")
     Integer count(@Param("queryParam") StationTimeSeriesQuery query);


     @DataScope(tableAlias = "stbprp")
     List<StSoilRDto> getStSoilRMinValue(@Param("queryParam") StationTimeSeriesQuery query);


     @DataScope(tableAlias = "stbprp")
     List<StSoilRDto> getStSoilRMaxValue(@Param("queryParam") StationTimeSeriesQuery query);
}
