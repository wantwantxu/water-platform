package com.bixww.sl.service.impl;

import com.bixww.sl.dao.StRsvrfsrBDao;
import com.bixww.sl.mapper.StRsvrfsrBMapper;
import com.bixww.sl.model.StRsvrfsrB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StRsvrfsrBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StRsvrfsrBServiceImpl implements StRsvrfsrBService {

    @Autowired
    private StRsvrfsrBMapper stRsvrfsrBMapper;

    @Autowired
    private StRsvrfsrBDao stRsvrfsrBDao;

    @Override
    public List<StRsvrfsrB> list(StationTimeSeriesQuery stationTimeSeriesQuery) {
        return stRsvrfsrBMapper.list(stationTimeSeriesQuery);
    }

    @Override
    public StRsvrfsrB get(String stcd) {
        return stRsvrfsrBMapper.getOne(stcd);
    }

}
