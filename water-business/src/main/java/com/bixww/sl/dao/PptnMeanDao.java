package com.bixww.sl.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.dto.PptnMeanDto;
import com.bixww.sl.query.StationTimeSeriesQuery;

import java.util.List;

public interface PptnMeanDao {
     @DataScope
     List<PptnMeanDto> listMaxDyp(StationTimeSeriesQuery stationTimeSeriesQuery);

     @DataScope
     List<PptnMeanDto> listMaxDrp(StationTimeSeriesQuery stationTimeSeriesQuery);

     @DataScope
     List<PptnMeanDto> drpList(StationTimeSeriesQuery stationTimeSeriesQuery);
}
