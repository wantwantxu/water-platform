package com.bixww.forecast.objects.dao;


import com.bixww.forecast.objects.dto.ArealRainDto;
import com.bixww.forecast.objects.query.ArealRainQuery;
import com.bixww.forecast.objects.query.HoursArealRainQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RainDao {
    List<Double> selectArealRain(@Param("query") ArealRainQuery query);

    List<ArealRainDto> selectHoursArealRain(@Param("query") HoursArealRainQuery query);
}
