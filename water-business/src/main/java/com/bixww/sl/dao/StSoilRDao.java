package com.bixww.sl.dao;

import com.bixww.secure.abac.annotation.DataScope;
import com.bixww.sl.dto.StSoilRDto;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.StSoilRQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StSoilRDao {
     @DataScope
     StSoilRDto getNew(@Param("queryParam") StSoilRQuery query);

     @DataScope
     List<StSoilRDto> listNew(@Param("queryParam") StSoilRQuery query);

     @DataScope
     List<StSoilRDto> list(@Param("queryParam") StSoilRQuery query);

     @DataScope
     Integer count(@Param("queryParam") StationTimeSeriesQuery query);


     @DataScope
     List<StSoilRDto> getStSoilRMinValue(@Param("queryParam") StationTimeSeriesQuery query);


     @DataScope
     List<StSoilRDto> getStSoilRMaxValue(@Param("queryParam") StationTimeSeriesQuery query);
}
