package com.bixww.sl.service;


import com.bixww.sl.dto.MixedWaterLevelDto;
import com.bixww.sl.query.WaterQuery;

import java.util.List;

/**
 * 功能描述: 实时水情
 */
public interface WaterService {


    List<MixedWaterLevelDto> listLatest(WaterQuery waterQuery);
}
