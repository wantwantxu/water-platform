package com.bixww.sl.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.dto.RiverMeanDto;
import com.bixww.sl.query.StationTimeSeriesQuery;

import java.util.List;

public interface RiverMeanDao {
     @DataScope
     List<RiverMeanDto> listMaxZQ(StationTimeSeriesQuery stationTimeSeriesQuery);
}
