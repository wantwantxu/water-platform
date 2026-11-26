package com.bixww.ss.service;

import com.bixww.ss.dto.SsBasinAreaRainfallDto;
import com.bixww.ss.model.SsBasin;
import com.bixww.ss.query.SsBasinAreaRainQuery;
import com.bixww.ss.query.SsBasinQuery;

import java.util.List;

public interface SsBasinService {

    int insert(SsBasinQuery query);

    int delete(String id);

    int deleteMultiple(List<String> ids);

    int update(SsBasinQuery query);

    List<SsBasin> list(SsBasinQuery query);

    List<SsBasin> searchByKeyword(String keyword);

    SsBasin detail(String id);

    List<SsBasinAreaRainfallDto> calcAreaRainfall(SsBasinAreaRainQuery query);
}
