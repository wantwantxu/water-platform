package com.bixww.sl.service;

import com.bixww.sl.model.StRsvrfsrB;
import com.bixww.sl.query.StationTimeSeriesQuery;

import java.util.List;

public interface StRsvrfsrBService{

    List<StRsvrfsrB> list(StationTimeSeriesQuery stationTimeSeriesQuery);

    StRsvrfsrB get(String stcd);

}
