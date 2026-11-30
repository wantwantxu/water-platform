package com.bixww.ss.service.impl;


import com.bixww.ss.dao.SsStationPushConfigDao;
import com.bixww.ss.dto.SsStationPushConfigDto;
import com.bixww.ss.mapper.SsStationPushConfigMapper;
import com.bixww.ss.model.SsStationPushConfig;
import com.bixww.ss.query.SsStationPushConfigQuery;
import com.bixww.ss.service.SsStationPushConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SsStationPushConfigServiceImpl implements SsStationPushConfigService  {

    @Autowired
    private SsStationPushConfigMapper ssStationPushConfigMapper;

    @Autowired
    private SsStationPushConfigDao ssStationPushConfigDao;



    @Override
    public List<SsStationPushConfigDto> list(SsStationPushConfigQuery query) {
        return ssStationPushConfigDao.list(query);
    }

    @Override
    public Integer update(SsStationPushConfig query) {
        return ssStationPushConfigMapper.updateById(query);
    }

    @Override
    public Integer delete(ArrayList<String> idList) {
        return ssStationPushConfigMapper.deleteBatchIds(idList);
    }

    @Override
    public Integer insert(List<SsStationPushConfig> query) {
        return ssStationPushConfigDao.insertAll(query);
    }


}
