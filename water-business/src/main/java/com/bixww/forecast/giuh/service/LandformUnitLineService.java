package com.bixww.forecast.giuh.service;

import com.bixww.forecast.giuh.dto.IUHFlowPoint;
import com.bixww.forecast.giuh.dto.LandformParams;
import com.bixww.forecast.giuh.dto.LandformUnitLineDto;
import com.bixww.forecast.giuh.dto.NetRainDto;
import com.bixww.forecast.giuh.query.LandformRunoffQuery;
import com.bixww.forecast.objects.dto.FcstObjectsRelStcdMeanDto;

import java.util.List;

public interface LandformUnitLineService {

    List<IUHFlowPoint> listRunoff(LandformRunoffQuery param);

    List<NetRainDto> listNetRain(List<FcstObjectsRelStcdMeanDto> relStcdMeanList, LandformParams params);

    List<LandformUnitLineDto> listUnitLine(Float rate, LandformParams params) ;

    public List<IUHFlowPoint> calcRunoff(List<NetRainDto> netRainList,
                                                List<LandformUnitLineDto> iuhList, LandformParams landformParams);
}
