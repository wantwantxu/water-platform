package com.bixww.forecast.singleforecast.service;

import com.bixww.forecast.singleforecast.dto.SingleStationForecastRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SingleStationForecastServiceTest {

    private final SingleStationForecastService service = new SingleStationForecastService();

    @Test
    void runsXajScenario() {
        Map<String, Object> result = service.run(request("xaj"));
        List<?> series = (List<?>) result.get("series");
        Map<?, ?> summary = (Map<?, ?>) result.get("summary");
        assertEquals(72, series.size());
        assertTrue(((Number) summary.get("peakQ")).doubleValue() > 0);
        assertNull(((Map<?, ?>) series.get(0)).get("z"));
    }

    @Test
    void runsApiScenario() {
        Map<String, Object> result = service.run(request("api"));
        assertEquals(72, ((List<?>) result.get("series")).size());
        assertTrue(((Number) ((Map<?, ?>) result.get("summary")).get("peakQ")).doubleValue() > 0);
    }

    @Test
    void rejectsInvalidAreaAndEvaporationLength() {
        SingleStationForecastRequest request = request("xaj");
        request.setArea(0.0);
        assertThrows(ResponseStatusException.class, () -> service.run(request));
        request.setArea(1000.0);
        request.setEvaporation(Collections.singletonList(1.0));
        assertThrows(ResponseStatusException.class, () -> service.run(request));
    }

    @Test
    void rejectsInvalidRainfallAndUnsupportedGiuhContract() {
        SingleStationForecastRequest invalidRequest = request("xaj");
        invalidRequest.setRainfall(Arrays.asList(1.0, null));
        assertThrows(ResponseStatusException.class, () -> service.run(invalidRequest));
        SingleStationForecastRequest giuhRequest = request("giuh");
        assertThrows(ResponseStatusException.class, () -> service.run(giuhRequest));
    }

    @Test
    void returnsFiniteEqualLengthSeriesForDryAndSingleHourInputs() {
        SingleStationForecastRequest request = request("xaj");
        request.setRainfall(Collections.singletonList(0.0));
        Map<?, ?> point = (Map<?, ?>) ((List<?>) service.run(request).get("series")).get(0);
        assertTrue(Double.isFinite(((Number) point.get("q")).doubleValue()));
        request.setModelKey("api");
        request.setBaseFlow(0.0);
        request.setRainfall(Collections.nCopies(24, 0.0));
        double[][] result = service.evaluate("api", new double[24], null, null, Collections.emptyMap());
        assertEquals(24, result[0].length);
        assertEquals(24, result[1].length);
        for (double value : result[1]) {
            assertEquals(0.0, value);
        }
    }

    private SingleStationForecastRequest request(String model) {
        SingleStationForecastRequest request = new SingleStationForecastRequest();
        request.setModelKey(model);
        request.setStcd("A");
        request.setStartTime("2026-11-30 08:00");
        request.setArea(1000.0);
        request.setBaseFlow(20.0);
        request.setWarnQ(200.0);
        request.setGuarQ(300.0);
        request.setRainfall(Collections.nCopies(72, 5.0));
        Map<String, Double> params = new HashMap<>();
        params.put("WU0", 12.0);
        params.put("WL0", 48.0);
        params.put("WD0", 40.0);
        request.setParams(params);
        return request;
    }
}
