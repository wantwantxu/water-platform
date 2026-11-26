package com.bixww.forecast.updown.dao;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.bixww.forecast.updown.dto.GpStationFlowDTO;
import com.bixww.forecast.updown.query.GpStationFlowQuery;

import java.util.List;

public interface GpStationFlowDao {

    /**
     */
    @DS("gp")
    List<GpStationFlowDTO> list(GpStationFlowQuery gpStationFlowQuery);
}
