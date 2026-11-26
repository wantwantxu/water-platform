package com.bixww.sl.service.impl;

import com.bixww.sl.dao.StRsvrfcchBDao;
import com.bixww.sl.dto.StRsvrfcchBDto;
import com.bixww.sl.mapper.StRsvrfcchBMapper;
import com.bixww.sl.model.StRsvrfcchB;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StRsvrfcchBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

;

/**
 * (StRsvrfcchB)表服务实现类
 *
 * @author makejava
 * @since 2022-12-27 19:26:02
 */
@Service("stRsvrfcchBService")
public class StRsvrfcchBServiceImpl implements StRsvrfcchBService {


    @Autowired
    private StRsvrfcchBMapper stRsvrfcchBMapper;

    @Autowired
    private StRsvrfcchBDao stRsvrfcchBDao;

    @Override
    public List<StRsvrfcchB> list(StationTimeSeriesQuery stationQuery) {
        return stRsvrfcchBMapper.list(stationQuery);
    }

    @Override
    public StRsvrfcchB get(String stcd) {
        return stRsvrfcchBMapper.getOne(stcd);
    }


    @Override
    public List<StRsvrfcchBDto> listType() {
        return stRsvrfcchBDao.listType();
    }
}

