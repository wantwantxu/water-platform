package com.bixww.forecast.objects.service;

import com.bixww.forecast.objects.dto.ArealRainDto;
import com.bixww.forecast.objects.query.ArealRainQuery;
import com.bixww.forecast.objects.query.HoursArealRainQuery;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface RainService {
    List<Double> getArealRain(ArealRainQuery query);

    List<ArealRainDto> getHoursArealRain(HoursArealRainQuery query);
}
