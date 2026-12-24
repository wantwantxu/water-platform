package com.bixww.forecast.singleforecast.service;

import com.bixww.forecast.singleforecast.dto.CalibrationRequest;
import com.bixww.forecast.singleforecast.mapper.FcstCalibrationConfigMapper;
import com.bixww.forecast.singleforecast.mapper.FcstCalibrationDetailMapper;
import com.bixww.forecast.singleforecast.mapper.FcstForecastRunMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

class ForecastCalibrationServiceTest {

    @Test
    void calibratesMuskingumOnOscillatingFlow() {
        ForecastHistoryService.Series upstream = series();
        ForecastHistoryService.Series downstream = series();
        ForecastHistoryService routing = spy(new ForecastHistoryService(null, null, null));
        doReturn(upstream).when(routing).loadFlow(eq("UP"), any(LocalDateTime.class), any(LocalDateTime.class));
        doReturn(downstream).when(routing).loadFlow(eq("DOWN"), any(LocalDateTime.class), any(LocalDateTime.class));
        ForecastCalibrationService service = new ForecastCalibrationService(
                mock(FcstCalibrationConfigMapper.class), mock(FcstCalibrationDetailMapper.class),
                mock(FcstForecastRunMapper.class), new ObjectMapper(),
                mock(SingleStationForecastService.class), routing, mock(ForecastWorkflowService.class));

        Object result = ReflectionTestUtils.invokeMethod(service, "calibrateMuskingum", request(), 1L);

        assertTrue(result instanceof java.util.Map);
        java.util.Map<?, ?> map = (java.util.Map<?, ?>) result;
        assertEquals(2, ((java.util.List<?>) map.get("convergence")).size());
        assertEquals("SYNTHETIC_DEMO", map.get("dataSource"));
    }

    private CalibrationRequest request() {
        CalibrationRequest request = new CalibrationRequest();
        request.setModelKey("muskingum");
        request.setStcd("DOWN");
        request.setUpstreamStcd("UP");
        request.setCalibrationStart("2025-01-01 00:00");
        request.setCalibrationEnd("2025-01-02 00:00");
        request.setValidationStart("2025-02-01 00:00");
        request.setValidationEnd("2025-02-02 00:00");
        return request;
    }

    private ForecastHistoryService.Series series() {
        ForecastHistoryService.Series series = new ForecastHistoryService.Series();
        series.source = "SYNTHETIC_DEMO";
        series.qArray = new double[72];
        series.q = new java.util.ArrayList<>();
        series.rainfallArray = new double[72];
        series.rainfall = new java.util.ArrayList<>();
        for (int i = 0; i < 72; i++) {
            series.qArray[i] = i % 2 == 0 ? 100 : 0;
            series.q.add(series.qArray[i]);
            series.rainfall.add(0d);
            series.times.add(LocalDateTime.of(2025, 1, 1, 0, 0).plusHours(i));
        }
        return series;
    }
}
