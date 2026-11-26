package com.bixww.sl.service.impl;
import com.bixww.sl.dao.WaterDao;
import com.bixww.sl.dto.MixedWaterLevelDto;
import com.bixww.sl.query.WaterQuery;
import com.bixww.sl.service.WaterService;
import com.bixww.sl.util.TimeRangeDefaultUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *
 */
@Service("waterService")
public class WaterServiceImpl implements WaterService {
    @Autowired
    private WaterDao dao;


    @Override
    public List<MixedWaterLevelDto> listLatest(WaterQuery waterQuery) {
        return dao.listLatest(TimeRangeDefaultUtils.fillDefaultTimeRange(
                waterQuery,
                WaterQuery::new,
                WaterQuery::getStartTime,
                WaterQuery::setStartTime,
                WaterQuery::getEndTime,
                WaterQuery::setEndTime
        ));
    }
}
