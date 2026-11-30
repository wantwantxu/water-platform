package com.bixww.ss.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.dto.SsBasinStationRainDto;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SsBasinRainfallDao {

    @DataScope
    List<SsBasinStationRainDto> listStationRainByDuration(@Param("basinId") String basinId,
                                                          @Param("durationHour") Integer durationHour,
                                                          @Param("endTime") LocalDateTime endTime);
}
