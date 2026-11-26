package com.bixww.forecast.pa.service;


import com.bixww.forecast.pa.model.SsPaStationParams;

import java.math.BigDecimal;

public interface SsPaStationParamsService {

    BigDecimal getMaxValueByStcd(String stcd);

    Integer update(SsPaStationParams SsPaStationParams);
}
