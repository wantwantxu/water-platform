package com.bixww.forecast.singleforecast.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForecastHistoryServiceTest {

    private final ForecastHistoryService service = new ForecastHistoryService(null, null, null);

    @Test
    void computesNseAndCenteredKge() {
        Map<String, Object> exact = service.metrics(new double[]{1, 2, 3}, new double[]{1, 2, 3});
        assertEquals(1.0, ((Number) exact.get("nse")).doubleValue(), 1e-12);
        assertEquals(1.0, ((Number) exact.get("kge")).doubleValue(), 1e-12);
        Map<String, Object> scaled = service.metrics(new double[]{1, 2, 3}, new double[]{2, 4, 6});
        assertEquals(-6.0, ((Number) scaled.get("nse")).doubleValue(), 1e-12);
        assertEquals(1 - Math.sqrt(2), ((Number) scaled.get("kge")).doubleValue(), 1e-12);
    }

    @Test
    void rejectsMismatchedAndConstantMetricSeries() {
        assertThrows(ResponseStatusException.class,
                () -> service.metrics(new double[]{1, 2}, new double[]{1, 2, 3}));
        assertThrows(ResponseStatusException.class,
                () -> service.metrics(new double[]{1, 1}, new double[]{1, 1}));
    }

    @Test
    void routesMuskingumWithNonnegativeStableCoefficients() {
        double[] outflow = service.routeMuskingum(new double[]{0, 10, 0, 0, 0}, 2, 0.25);
        assertEquals(0.0, outflow[1], 1e-12);
        assertEquals(5.0, outflow[2], 1e-12);
        assertEquals(0.0, outflow[0]);
        for (double value : outflow) {
            assertTrue(Double.isFinite(value) && value >= 0);
        }
        assertThrows(ResponseStatusException.class,
                () -> service.routeMuskingum(new double[]{1}, 2, 0.9));
        assertThrows(ResponseStatusException.class,
                () -> service.routeMuskingum(new double[]{1}, Double.NaN, 0.2));
    }

    @Test
    void fitsKnownLinearRelation() {
        double[] coefficients = ForecastHistoryService.regression(
                new double[]{1, 2, 3, 4}, new double[]{5, 8, 11, 14});
        assertArrayEquals(new double[]{3, 2}, coefficients, 1e-12);
    }
}
