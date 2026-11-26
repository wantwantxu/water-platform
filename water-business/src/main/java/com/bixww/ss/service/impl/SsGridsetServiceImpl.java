package com.bixww.ss.service.impl;


import com.bixww.ss.dao.SsGridsetDao;
import com.bixww.ss.mapper.SsGridsetMapper;
import com.bixww.ss.model.SsGridset;
import com.bixww.ss.query.SsGridsetQuery;
import com.bixww.ss.service.SsGridsetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.util.*;

@Service
public class SsGridsetServiceImpl implements SsGridsetService {
    @Autowired
    private SsGridsetMapper SsgridsetMapper;
    @Autowired
    private SsGridsetDao SsgridsetDao;


    @Override
    public boolean read(String url) {
        return false;
    }

    @Override
    public List<SsGridset> list(String riverBasinId, Integer range) {
        SsGridsetQuery gridsetQuery = new SsGridsetQuery();
        gridsetQuery.setRiverBasinId(riverBasinId);
        gridsetQuery.setRange(range);
        return SsgridsetMapper.list(gridsetQuery);
    }

    @Override
    public List<Map<String, String>> list(SsGridsetQuery gridsetQuery) {
        List<SsGridset> list = SsgridsetMapper.list(gridsetQuery);
        List<Map<String, String>> listMap = new ArrayList<>();
        TreeMap<Float, List<SsGridset>> map = new TreeMap<>();
        for (SsGridset gridset : list) {
            float lat = gridset.getLat();
            if (map.containsKey(lat)) {
                map.get(lat).add(gridset);
            } else {
                List<SsGridset> listGridset = new ArrayList<>();
                listGridset.add(gridset);
                map.put(lat, listGridset);
            }
        }
        for (Map.Entry<Float, List<SsGridset>> entry : map.entrySet()) {
            List<SsGridset> listGridset = entry.getValue();
            Map<String, String> _map = new HashMap<String, String>();
            _map.put("lat", entry.getKey().toString());
            for (SsGridset gridset : listGridset) {
                _map.put(gridset.getLon().toString(), gridset.getData().toString());
            }
            listMap.add(_map);
        }
        return listMap;
    }

    @Override
    public List<String> listLon(SsGridsetQuery gridsetQuery) {
        return SsgridsetDao.listLon(gridsetQuery.getTm());
    }


    @Override
    public String getNewTm() {
        return SsgridsetDao.getNewTm();
    }

    @Override
    public List<SsGridset> listSum(SsGridsetQuery gridsetQuery) {
        String newTm = this.getNewTm();
        Integer hour = gridsetQuery.getHour();
        if(hour <= 24){
            gridsetQuery.setStartHour(1);
            gridsetQuery.setEndHour(hour);
        }else{
            gridsetQuery.setStartHour(hour - 23);
            gridsetQuery.setEndHour(hour);
        }
        gridsetQuery.setTm(newTm);
        return SsgridsetDao.listSum(gridsetQuery);
    }
}
