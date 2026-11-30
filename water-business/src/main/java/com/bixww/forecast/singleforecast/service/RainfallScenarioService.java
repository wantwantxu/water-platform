package com.bixww.forecast.singleforecast.service;

import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.sl.util.StationAccessGuard;
import com.bixww.forecast.singleforecast.dto.RainfallScenarioRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class RainfallScenarioService {

    private final JdbcTemplate jdbcTemplate;

    public RainfallScenarioService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public Map<String, Object> generate(RainfallScenarioRequest request) {
        if (request == null || blank(request.getStcd())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 不能为空");
        }
        String stcd = request.getStcd().trim();
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        int hours = request.getHours() == null ? 72 : request.getHours();
        if (hours < 1 || hours > 720) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hours 必须为 1-720");
        }
        double total = request.getTotalRainfall() == null ? hours * 1.8 : nonnegative(request.getTotalRainfall(), "totalRainfall");
        long seed = request.getSeed() == null ? 20261130L : request.getSeed();
        Random random = new Random(seed);
        double[] rain = new double[hours];
        int peakStep = Math.max(1, hours / 3);
        double width = Math.max(2.0, hours / 12.0);
        double rawTotal = 0;
        for (int i = 0; i < hours; i++) {
            double background = 0.15 + 0.3 * Math.abs(Math.sin((i + 1) / 8.0));
            double event = Math.exp(-Math.pow((i - peakStep) / width, 2));
            rain[i] = Math.max(0, (background + event * 7) * (0.85 + random.nextDouble() * 0.3));
            rawTotal += rain[i];
        }
        double factor = total / rawTotal;
        double peakLimit = request.getPeakRainfall() == null
                ? Double.POSITIVE_INFINITY : positive(request.getPeakRainfall(), "peakRainfall");
        for (int i = 0; i < hours; i++) {
            rain[i] = Math.round(rain[i] * factor * 10000.0) / 10000.0;
        }
        double actualPeak = 0;
        for (double value : rain) {
            actualPeak = Math.max(actualPeak, value);
        }
        if (request.getPeakRainfall() != null && actualPeak > peakLimit) {
            double adjust = peakLimit / actualPeak;
            for (int i = 0; i < hours; i++) {
                rain[i] = Math.round(rain[i] * adjust * 10000.0) / 10000.0;
            }
        }
        LocalDateTime start = SingleStationTimeParser.parse(request.getStartTime());
        Number id = jdbcTemplate.queryForObject(
                "INSERT INTO ss_fcst_rainfall_scenario(stcd, scenario_name, start_time, hours, seed, created_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id",
                Long.class, stcd, defaultName(request.getScenarioName(), start, seed), Timestamp.valueOf(start), hours, seed, username());
        long scenarioId = id.longValue();
        for (int i = 0; i < hours; i++) {
            jdbcTemplate.update("INSERT INTO ss_fcst_rainfall_detail(scenario_id, step, tm, rainfall) VALUES (?, ?, ?, ?)",
                    scenarioId, i + 1, Timestamp.valueOf(start.plusHours(i)), rain[i]);
        }
        return get(scenarioId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(long id) {
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT * FROM ss_fcst_rainfall_scenario WHERE id = ?", (rs, rowNum) -> scenario(rs), id);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "雨量情景不存在");
        }
        Map<String, Object> result = rows.get(0);
        StationAccessGuard.checkStations(Collections.singletonList((String) result.get("stcd")));
        result.put("rainfall", jdbcTemplate.queryForList(
                "SELECT rainfall FROM ss_fcst_rainfall_detail WHERE scenario_id = ? ORDER BY step", Double.class, id));
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(String stcd, int limit) {
        if (blank(stcd)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 不能为空");
        }
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        return jdbcTemplate.query("SELECT * FROM ss_fcst_rainfall_scenario WHERE stcd = ? ORDER BY create_time DESC LIMIT ?",
                (rs, rowNum) -> scenario(rs), stcd, boundedLimit(limit));
    }

    private Map<String, Object> scenario(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("stcd", rs.getString("stcd"));
        row.put("scenarioName", rs.getString("scenario_name"));
        row.put("source", rs.getString("source"));
        row.put("startTime", rs.getTimestamp("start_time").toLocalDateTime().toString());
        row.put("hours", rs.getInt("hours"));
        row.put("seed", rs.getLong("seed"));
        row.put("status", rs.getString("status"));
        row.put("createTime", rs.getTimestamp("create_time").toLocalDateTime().toString());
        row.put("createdBy", rs.getString("created_by"));
        return row;
    }

    private int boundedLimit(int limit) {
        return Math.max(1, Math.min(limit <= 0 ? 20 : limit, 100));
    }

    private double nonnegative(Double value, String name) {
        if (value == null || !Double.isFinite(value) || value < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 不能小于 0");
        }
        return value;
    }

    private double positive(Double value, String name) {
        double result = nonnegative(value, name);
        if (result == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 必须大于 0");
        }
        return result;
    }

    private String defaultName(String name, LocalDateTime start, long seed) {
        return blank(name) ? "模拟降雨 " + start.toLocalDate() + " #" + seed : name.trim();
    }

    private String username() {
        try {
            return SecurityUtils.getUser() == null ? null : SecurityUtils.getUser().getUsername();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
