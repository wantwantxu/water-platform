package com.bixww.forecast.singleforecast.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.forecast.singleforecast.dto.RainfallScenarioRequest;
import com.bixww.forecast.singleforecast.mapper.FcstRainfallDetailMapper;
import com.bixww.forecast.singleforecast.mapper.FcstRainfallScenarioMapper;
import com.bixww.forecast.singleforecast.model.FcstRainfallDetail;
import com.bixww.forecast.singleforecast.model.FcstRainfallScenario;
import com.bixww.sl.util.StationAccessGuard;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class RainfallScenarioService {

    private final FcstRainfallScenarioMapper scenarioMapper;
    private final FcstRainfallDetailMapper detailMapper;

    public RainfallScenarioService(FcstRainfallScenarioMapper scenarioMapper,
                                   FcstRainfallDetailMapper detailMapper) {
        this.scenarioMapper = scenarioMapper;
        this.detailMapper = detailMapper;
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
        LocalDateTime now = LocalDateTime.now();

        FcstRainfallScenario scenario = new FcstRainfallScenario();
        scenario.setStcd(stcd);
        scenario.setScenarioName(defaultName(request.getScenarioName(), start, seed));
        scenario.setSource("SIMULATED");
        scenario.setStartTime(start);
        scenario.setHours(hours);
        scenario.setSeed(seed);
        scenario.setStatus("READY");
        scenario.setCreatedBy(username());
        scenario.setCreateTime(now);
        scenarioMapper.insert(scenario);
        long scenarioId = scenario.getId();

        List<FcstRainfallDetail> details = new ArrayList<>(hours);
        for (int i = 0; i < hours; i++) {
            FcstRainfallDetail detail = new FcstRainfallDetail();
            detail.setScenarioId(scenarioId);
            detail.setStep(i + 1);
            detail.setTm(start.plusHours(i));
            detail.setRainfall(rain[i]);
            details.add(detail);
        }
        for (FcstRainfallDetail detail : details) {
            detailMapper.insert(detail);
        }
        return get(scenarioId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(long id) {
        FcstRainfallScenario entity = scenarioMapper.selectById(id);
        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "雨量情景不存在");
        }
        StationAccessGuard.checkStations(Collections.singletonList(entity.getStcd()));
        Map<String, Object> result = toScenarioMap(entity);
        List<FcstRainfallDetail> details = detailMapper.selectList(new LambdaQueryWrapper<FcstRainfallDetail>()
                .eq(FcstRainfallDetail::getScenarioId, id)
                .orderByAsc(FcstRainfallDetail::getStep));
        List<Double> rainfall = new ArrayList<>(details.size());
        for (FcstRainfallDetail detail : details) {
            rainfall.add(detail.getRainfall());
        }
        result.put("rainfall", rainfall);
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(String stcd, int limit) {
        if (blank(stcd)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 不能为空");
        }
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        List<FcstRainfallScenario> list = scenarioMapper.selectList(new LambdaQueryWrapper<FcstRainfallScenario>()
                .eq(FcstRainfallScenario::getStcd, stcd)
                .orderByDesc(FcstRainfallScenario::getCreateTime)
                .last("LIMIT " + boundedLimit(limit)));
        List<Map<String, Object>> out = new ArrayList<>(list.size());
        for (FcstRainfallScenario item : list) {
            out.add(toScenarioMap(item));
        }
        return out;
    }

    private Map<String, Object> toScenarioMap(FcstRainfallScenario entity) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("stcd", entity.getStcd());
        row.put("scenarioName", entity.getScenarioName());
        row.put("source", entity.getSource());
        row.put("startTime", entity.getStartTime() == null ? null : entity.getStartTime().toString());
        row.put("hours", entity.getHours());
        row.put("seed", entity.getSeed());
        row.put("status", entity.getStatus());
        row.put("createTime", entity.getCreateTime() == null ? null : entity.getCreateTime().toString());
        row.put("createdBy", entity.getCreatedBy());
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
