package com.bixww.forecast.singleforecast.service;

import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.forecast.singleforecast.dto.SingleStationForecastRequest;
import com.bixww.forecast.singleforecast.mapper.FcstCalibrationConfigMapper;
import com.bixww.forecast.singleforecast.mapper.FcstCalibrationDetailMapper;
import com.bixww.forecast.singleforecast.mapper.FcstForecastRunMapper;
import com.bixww.forecast.singleforecast.model.FcstCalibrationConfig;
import com.bixww.forecast.singleforecast.model.FcstForecastRun;
import com.bixww.sl.util.StationAccessGuard;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ForecastWorkflowService {

    private final FcstForecastRunMapper runMapper;
    private final FcstCalibrationConfigMapper calibrationConfigMapper;
    private final FcstCalibrationDetailMapper calibrationDetailMapper;
    private final ObjectMapper objectMapper;
    private final SingleStationForecastService calculator;
    private final RainfallScenarioService scenarios;
    private final ForecastHistoryService history;

    public ForecastWorkflowService(FcstForecastRunMapper runMapper,
                                   FcstCalibrationConfigMapper calibrationConfigMapper,
                                   FcstCalibrationDetailMapper calibrationDetailMapper,
                                   ObjectMapper objectMapper,
                                   SingleStationForecastService calculator,
                                   RainfallScenarioService scenarios, ForecastHistoryService history) {
        this.runMapper = runMapper;
        this.calibrationConfigMapper = calibrationConfigMapper;
        this.calibrationDetailMapper = calibrationDetailMapper;
        this.objectMapper = objectMapper;
        this.calculator = calculator;
        this.scenarios = scenarios;
        this.history = history;
    }

    public Map<String, Object> run(SingleStationForecastRequest request) {
        if (request == null || blank(request.getStcd())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 不能为空");
        }
        String stcd = request.getStcd().trim();
        request.setStcd(stcd);
        if (!blank(request.getUpstreamStcd())) {
            request.setUpstreamStcd(request.getUpstreamStcd().trim());
        }
        StationAccessGuard.checkStations(stations(request));
        String model = request.getModelKey() == null ? "" : request.getModelKey().trim().toLowerCase();
        request.setModelKey(model);
        if (!Arrays.asList("xaj", "api", "muskingum", "updown").contains(model)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持的预报模型：" + model);
        }
        try {
            Map<String, Object> prepared = prepare(request);
            double[] rain = (double[]) prepared.get("rain");
            double[] netRain;
            double[] q;
            Map<String, Double> params = request.getParams() == null ? new LinkedHashMap<>() : request.getParams();
            Map<String, Object> routing = new LinkedHashMap<>();
            if ("muskingum".equals(model) || "updown".equals(model)) {
                if (blank(request.getUpstreamStcd())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, model + " 模型需要 upstreamStcd");
                }
                StationAccessGuard.checkStations(Collections.singletonList(request.getUpstreamStcd()));
            }
            if (request.getCalibrationId() != null) {
                Map<String, Object> calibration = calibration(request.getCalibrationId());
                boolean routingModel = "muskingum".equals(model) || "updown".equals(model);
                if (!model.equals(calibration.get("modelKey"))
                        || !"SUCCESS".equals(calibration.get("status"))
                        || !stcd.equals(calibration.get("stcd"))
                        || (routingModel && !request.getUpstreamStcd().equals(calibration.get("upstreamStcd")))
                        || (!routingModel && calibration.get("upstreamStcd") != null)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "率定记录与当前模型或站点不匹配或尚未成功");
                }
            }
            if ("muskingum".equals(model)) {
                double[] inflow = upstreamFlow(request, rain, params);
                double k = number(params, "K", 2.0);
                double x = number(params, "X", 0.25);
                q = history.routeMuskingum(inflow, k, x);
                double[][] upstream = calculator.evaluate("api", rain, null, request.getArea(), params);
                netRain = upstream[0];
                routing.put("K", k);
                routing.put("X", x);
                routing.put("initialFlow", inflow[0]);
            } else if ("updown".equals(model)) {
                double[] inflow = upstreamFlow(request, rain, params);
                Map<String, Object> relationMap = loadRelation(request);
                int lag = ((Number) relationMap.get("lagHours")).intValue();
                double a = ((Number) relationMap.get("a")).doubleValue();
                double b = ((Number) relationMap.get("b")).doubleValue();
                q = new double[inflow.length];
                for (int i = 0; i < q.length; i++) {
                    q[i] = a * inflow[Math.max(0, i - lag)] + b;
                }
                double[][] upstream = calculator.evaluate("api", rain, null, request.getArea(), params);
                netRain = upstream[0];
                routing.put("lagHours", lag);
                routing.put("a", a);
                routing.put("b", b);
                routing.put("nse", relationMap.get("nse"));
                routing.put("relationSource", relationMap.get("dataSource"));
            } else {
                double[][] result = calculator.evaluate(model, rain, doubles(request.getEvaporation()), request.getArea(), params);
                netRain = result[0];
                q = result[1];
            }
            for (double value : q) {
                if (!Double.isFinite(value) || value < 0) {
                    throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "预报结果包含无效流量，请检查模型参数与率定关系");
                }
            }
            double baseFlow = optional(request.getBaseFlow(), 0.0, "baseFlow");
            if (baseFlow < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "baseFlow 不能小于 0");
            }
            for (int i = 0; i < q.length; i++) {
                q[i] += baseFlow * Math.pow(0.98, i);
            }
            LocalDateTime start = (LocalDateTime) prepared.get("start");
            Map<String, Object> result = calculator.buildResult(start, rain, netRain, q, request);
            result.put("modelKey", model);
            result.put("stcd", stcd);
            result.put("scenarioId", request.getScenarioId());
            result.put("params", params);
            if (!routing.isEmpty()) {
                result.put("routing", routing);
            }
            Long runId = persist(request, "SUCCESS", start, start.plusHours(q.length - 1), result, null);
            result.put("runId", runId);
            return result;
        } catch (RuntimeException exception) {
            LocalDateTime start;
            try {
                start = SingleStationTimeParser.parse(request.getStartTime());
            } catch (RuntimeException ignored) {
                start = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
            }
            persist(request, "FAILED", start, start, Collections.<String, Object>emptyMap(),
                    exception instanceof ResponseStatusException ? exception.getMessage() : "预报计算失败：" + exception.getMessage());
            if (exception instanceof ResponseStatusException) {
                throw exception;
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "预报计算失败：" + exception.getMessage(), exception);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> prepare(SingleStationForecastRequest request) {
        Long scenarioId = request.getScenarioId();
        if (scenarioId != null) {
            Map<String, Object> scenario = scenarios.get(scenarioId);
            String scenarioStcd = (String) scenario.get("stcd");
            if ("muskingum".equals(request.getModelKey()) || "updown".equals(request.getModelKey())) {
                if (!scenarioStcd.equals(request.getUpstreamStcd())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "上下游/马斯京根雨量情景 stcd 必须为上游站");
                }
            } else if (!scenarioStcd.equals(request.getStcd())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "雨量情景 stcd 与预报站点不一致");
            }
            request.setStartTime((String) scenario.get("startTime"));
            request.setRainfall((List<Double>) scenario.get("rainfall"));
        }
        double[] rain = calculator.validatedRainfall(request);        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rain", rain);
        result.put("start", SingleStationTimeParser.parse(request.getStartTime()));
        return result;
    }

    private double[] upstreamFlow(SingleStationForecastRequest request, double[] rain, Map<String, Double> params) {
        if (request.getUpstreamFlow() != null) {
            double[] flow = new double[request.getUpstreamFlow().size()];
            for (int i = 0; i < flow.length; i++) {
                Double value = request.getUpstreamFlow().get(i);
                if (value == null || !Double.isFinite(value) || value < 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "upstreamFlow 包含无效数值");
                }
                flow[i] = value;
            }
            if (flow.length != rain.length) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "upstreamFlow 必须与降雨过程等长");
            }
            return flow;
        }
        return calculator.evaluate("api", rain, null, request.getArea(), params)[1];
    }

    private Map<String, Object> loadRelation(SingleStationForecastRequest request) {
        if (request.getCalibrationId() != null) {
            Map<String, Object> calibration = calibration(request.getCalibrationId());
            if (!"updown".equals(calibration.get("modelKey")) || !"SUCCESS".equals(calibration.get("status"))
                    || !request.getStcd().equals(calibration.get("stcd"))
                    || !request.getUpstreamStcd().equals(calibration.get("upstreamStcd"))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "上下游率定记录与当前站点不匹配或尚未成功");
            }
            Map<String, Object> relation = new LinkedHashMap<>();
            relation.put("lagHours", ((Number) calibration.get("lag_hours")).intValue());
            relation.put("a", ((Number) calibration.get("coefficient_a")).doubleValue());
            relation.put("b", ((Number) calibration.get("coefficient_b")).doubleValue());
            relation.put("nse", Double.parseDouble(String.valueOf(calibration.get("result_score"))));
            relation.put("dataSource", calibration.get("dataSource"));
            return relation;
        }
        FcstCalibrationConfig raw = calibrationConfigMapper.selectLatestUpdownCalibration(request.getStcd(), request.getUpstreamStcd());
        if (raw == null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "上下游模型尚未率定，请先执行上下游率定");
        }
        Map<String, Object> relation = new LinkedHashMap<>();
        relation.put("lagHours", raw.getLagHours());
        relation.put("a", raw.getCoefficientA());
        relation.put("b", raw.getCoefficientB());
        relation.put("nse", Double.parseDouble(String.valueOf(raw.getResultScore())));
        relation.put("dataSource", raw.getDataSource());
        return relation;
    }

    public Map<String, Object> listRuns(String stcd, int limit) {
        if (blank(stcd)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 不能为空");
        }
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        return runPage(stcd, null, limit);
    }

    public Map<String, Object> listModelRuns(String stcd, String modelKey, int limit) {
        if (blank(stcd) || blank(modelKey)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 和 modelKey 不能为空");
        }
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        return runPage(stcd, modelKey.trim().toLowerCase(), limit);
    }

    public Map<String, Object> getRun(long id) {
        FcstForecastRun raw = runMapper.selectById(id);
        if (raw == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "预报运行记录不存在");
        }
        List<String> stations = new ArrayList<>();
        stations.add(raw.getStcd());
        if (raw.getUpstreamStcd() != null) {
            stations.add(raw.getUpstreamStcd());
        }
        StationAccessGuard.checkStations(stations);
        Map<String, Object> row = baseRunMap(raw);
        row.put("result", parse(raw.getResultJson()));
        row.put("summary", parse(raw.getSummaryJson()));
        row.put("request", parse(raw.getRequestJson()));
        return row;
    }

    private Map<String, Object> baseRunMap(FcstForecastRun raw) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", raw.getId());
        row.put("modelKey", raw.getModelKey());
        row.put("stcd", raw.getStcd());
        row.put("upstreamStcd", raw.getUpstreamStcd());
        row.put("scenarioId", raw.getScenarioId());
        row.put("calibrationId", raw.getCalibrationId());
        row.put("runType", raw.getRunType());
        row.put("status", raw.getStatus());
        row.put("startTime", timeStr(raw.getStartTime()));
        row.put("endTime", timeStr(raw.getEndTime()));
        row.put("dataSource", raw.getDataSource());
        row.put("createTime", timeStr(raw.getCreateTime()));
        row.put("errorMessage", raw.getErrorMessage());
        row.put("metrics", parse(raw.getMetricsJson()));
        return row;
    }

    private Map<String, Object> runPage(String stcd, String modelKey, int limit) {
        List<FcstForecastRun> rawRows = runMapper.listRecent(stcd, modelKey,
                Math.max(1, Math.min(limit <= 0 ? 20 : limit, 100)));
        List<Map<String, Object>> rows = new ArrayList<>(rawRows.size());
        for (FcstForecastRun raw : rawRows) {
            Map<String, Object> row = baseRunMap(raw);
            row.put("summary", parse(raw.getSummaryJson()));
            rows.add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", rows);
        result.put("total", rows.size());
        return result;
    }

    private Long persist(SingleStationForecastRequest request, String status, LocalDateTime start,
                         LocalDateTime end, Map<String, Object> result, String error) {
        try {
            Map<String, Object> summary = result.get("summary") instanceof Map
                    ? (Map<String, Object>) result.get("summary") : Collections.<String, Object>emptyMap();
            Object metrics = result.get("metrics");
            FcstForecastRun run = new FcstForecastRun();
            run.setModelKey(request.getModelKey());
            run.setStcd(request.getStcd());
            run.setUpstreamStcd(emptyToNull(request.getUpstreamStcd()));
            run.setScenarioId(request.getScenarioId());
            run.setCalibrationId(request.getCalibrationId());
            run.setRunType(blank(request.getRunType()) ? "FORECAST" : request.getRunType());
            run.setStatus(status);
            run.setStartTime(start);
            run.setEndTime(end);
            run.setRequestJson(json(request));
            run.setResultJson(json(result));
            run.setSummaryJson(json(summary));
            run.setMetricsJson(metrics == null ? null : json(metrics));
            run.setDataSource(result.get("dataSource") == null ? null : String.valueOf(result.get("dataSource")));
            run.setCreatedBy(username());
            run.setErrorMessage(error == null ? null : error.substring(0, Math.min(error.length(), 2000)));
            runMapper.insert(run);
            return run.getId();
        } catch (RuntimeException persistenceError) {
            if ("SUCCESS".equals(status)) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "预报计算成功但运行记录保存失败", persistenceError);
            }
            return null;
        }
    }

    public Map<String, Object> calibration(long id) {
        FcstCalibrationConfig config = calibrationConfigMapper.selectById(id);
        if (config == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "率定记录不存在");
        }
        Map<String, Object> row = calibrationMap(config);
        StationAccessGuard.checkStations(stations(row));
        row.put("params", calibrationDetailMapper.listParamsByCalibrationId(id));
        return row;
    }

    public List<Map<String, Object>> calibrations(String stcd, String modelKey) {
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        List<FcstCalibrationConfig> rawRows = calibrationConfigMapper.listByStation(stcd, modelKey);
        List<Map<String, Object>> rows = new ArrayList<>(rawRows.size());
        for (FcstCalibrationConfig raw : rawRows) {
            Map<String, Object> row = calibrationMap(raw);
            StationAccessGuard.checkStations(stations(row));
            rows.add(row);
        }
        return rows;
    }

    private Map<String, Object> calibrationMap(FcstCalibrationConfig raw) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", raw.getId());
        row.put("schemeName", raw.getSchemeName());
        row.put("modelKey", raw.getModelKey());
        row.put("stcd", raw.getStcd());
        row.put("upstreamStcd", raw.getUpstreamStcd());
        row.put("status", raw.getStatus());
        row.put("dataSource", raw.getDataSource());
        row.put("metrics", parse(raw.getMetricsJson()));
        row.put("convergence", parse(raw.getConvergenceJson()));
        row.put("errorMessage", raw.getErrorMessage());
        row.put("calibration_start", raw.getCalibrationStart());
        row.put("calibration_end", raw.getCalibrationEnd());
        row.put("validation_start", raw.getValidationStart());
        row.put("validation_end", raw.getValidationEnd());
        row.put("lag_hours", raw.getLagHours());
        row.put("coefficient_a", raw.getCoefficientA());
        row.put("coefficient_b", raw.getCoefficientB());
        row.put("result_score", raw.getResultScore());
        return row;
    }

    private String timeStr(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime) {
            return value.toString();
        }
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toLocalDateTime().toString();
        }
        return String.valueOf(value);
    }

    private List<String> stations(Map<String, Object> row) {
        List<String> result = new ArrayList<>();
        if (row.get("stcd") != null) {
            result.add((String) row.get("stcd"));
        }
        if (row.get("upstreamStcd") != null) {
            result.add((String) row.get("upstreamStcd"));
        }
        return result;
    }

    private List<String> stations(SingleStationForecastRequest request) {
        List<String> result = new ArrayList<>();
        result.add(request.getStcd());
        if (!blank(request.getUpstreamStcd())) {
            result.add(request.getUpstreamStcd().trim());
        }
        return result;
    }

    private Object parse(String value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.readValue(value, Object.class);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "运行记录 JSON 解析失败", exception);
        }
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "运行记录序列化失败", exception);
        }
    }

    private String username() {
        try {
            return SecurityUtils.getUser() == null ? null : SecurityUtils.getUser().getUsername();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private double[] doubles(List<Double> values) {
        if (values == null) {
            return null;
        }
        double[] result = new double[values.size()];
        for (int i = 0; i < result.length; i++) {
            Double value = values.get(i);
            if (value == null || !Double.isFinite(value) || value < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "evaporation 包含无效数值");
            }
            result[i] = value;
        }
        return result;
    }

    private double number(Map<String, Double> params, String name, double defaultValue) {
        Double value = params.get(name);
        if (value == null) {
            return defaultValue;
        }
        if (!Double.isFinite(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 必须为有限数值");
        }
        return value;
    }

    private double optional(Double value, double defaultValue, String name) {
        double result = value == null ? defaultValue : value;
        if (!Double.isFinite(result)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 必须为有限数值");
        }
        return result;
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String emptyToNull(String value) {
        return blank(value) ? null : value.trim();
    }
}
