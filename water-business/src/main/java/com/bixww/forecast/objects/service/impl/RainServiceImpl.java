package com.bixww.forecast.objects.service.impl;

import com.bixww.forecast.objects.dao.RainDao;
import com.bixww.forecast.objects.dto.ArealRainDto;
import com.bixww.forecast.objects.query.ArealRainQuery;
import com.bixww.forecast.objects.query.HoursArealRainQuery;
import com.bixww.forecast.objects.service.RainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class RainServiceImpl implements RainService {
    @Autowired
    private RainDao dao;

    /**
     * 查询面雨量
     */
    public List<Double> getArealRain(ArealRainQuery query) {
        return dao.selectArealRain(query);
    }

    @Override
    public List<ArealRainDto> getHoursArealRain(HoursArealRainQuery query) {
        return dao.selectHoursArealRain(query);
    }
}
