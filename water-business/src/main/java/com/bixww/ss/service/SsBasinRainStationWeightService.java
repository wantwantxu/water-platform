package com.bixww.ss.service;

import com.bixww.ss.model.SsBasinRainStationWeight;
import com.bixww.ss.query.SsBasinRainStationWeightQuery;

import java.util.List;

public interface SsBasinRainStationWeightService {

    int insert(SsBasinRainStationWeightQuery query);

    int delete(String id);

    int deleteMultiple(List<String> ids);

    int update(SsBasinRainStationWeightQuery query);

    List<SsBasinRainStationWeight> list(SsBasinRainStationWeightQuery query);

    SsBasinRainStationWeight detail(String id);
}
