package com.bixww.platform.scheduler;

import com.bixww.sl.dao.StRiverRDao;
import com.bixww.sl.dao.StRsvrRDao;
import com.bixww.sl.mapper.StRiverRMapper;
import com.bixww.sl.mapper.StRsvrRMapper;
import com.bixww.stats.schedule.DailyStatsScheduleService;
import com.bixww.stats.service.SsStatsWaterDayService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class DailyStatsScheduleServiceTest {

    @Test
    void shouldSkipCalculationWhenJobIsDisabled() {
        StRiverRDao riverDao = mock(StRiverRDao.class);
        StRsvrRDao rsvrDao = mock(StRsvrRDao.class);
        DailyStatsScheduleService service = new DailyStatsScheduleService();
        ReflectionTestUtils.setField(service, "enabled", false);
        ReflectionTestUtils.setField(service, "stRiverRDao", riverDao);
        ReflectionTestUtils.setField(service, "stRsvrRDao", rsvrDao);
        ReflectionTestUtils.setField(service, "stRiverRMapper", mock(StRiverRMapper.class));
        ReflectionTestUtils.setField(service, "stRsvrRMapper", mock(StRsvrRMapper.class));
        ReflectionTestUtils.setField(service, "ssDayavRiverService", mock(SsStatsWaterDayService.class));

        service.calcDailyAverage();

        verifyNoInteractions(riverDao, rsvrDao);
    }
}
