package com.bixww.ss.service.impl;

import com.bixww.ss.mapper.SsRegionMapper;
import com.bixww.ss.model.SsRegion;
import com.bixww.ss.query.SsRegionQuery;
import com.bixww.ss.service.SsRegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SsRegionServiceImpl implements SsRegionService {


    @Autowired
    private SsRegionMapper mapper;


    @Override
    public List<SsRegion> list(SsRegionQuery query) {
        return mapper.list(query);
    }

    @Override
    public Map<String, String> getMap() {
        Map<String, String>  map=new HashMap<>();
        List<SsRegion>  list=mapper.list(new SsRegionQuery());
        for(SsRegion ssRegion:list){
            map.put(ssRegion.getAddvcd(),ssRegion.getName());
        }

        return map;
    }
}
