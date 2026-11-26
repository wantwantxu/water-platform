package com.bixww.ss.service;

import com.bixww.ss.model.SsRegion;
import com.bixww.ss.query.SsRegionQuery;

import java.util.List;
import java.util.Map;

public interface SsRegionService {

    List<SsRegion> list(SsRegionQuery query);


    Map<String,String> getMap();
}
