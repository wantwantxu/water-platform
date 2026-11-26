package com.bixww.sl.service;

import com.bixww.sl.dto.StRsvrfcchBDto;
import com.bixww.sl.model.StRsvrfcchB;
import com.bixww.sl.query.StationTimeSeriesQuery;

import java.util.List;

/**
 * (StRsvrfcchB)表服务接口
 *
 * @author makejava
 * @since 2022-12-27 19:26:01
 */
public interface StRsvrfcchBService {

    List<StRsvrfcchB> list(StationTimeSeriesQuery stationQuery);

    StRsvrfcchB get(String stcd);

    List<StRsvrfcchBDto> listType();
}


