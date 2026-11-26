package com.bixww.stats.service.impl;

import com.bixww.sl.service.StStbprpBService;
import com.bixww.stats.service.StationCounterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StationCounterServiceImpl implements StationCounterService {
    @Autowired
    private StStbprpBService stStbprpBService;

    @Override
    public List<Map<String, Object>> list() {
        return null;
    }
}
