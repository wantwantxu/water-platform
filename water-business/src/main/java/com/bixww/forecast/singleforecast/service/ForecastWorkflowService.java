package com.bixww.forecast.singleforecast.service;

import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.forecast.singleforecast.dto.SingleStationForecastRequest;
import com.bixww.sl.util.StationAccessGuard;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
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

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final SingleStationForecastService calculator;
    private final RainfallScenarioService scenarios;
    private final ForecastHistoryService history;

    public ForecastWorkflowService(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper,
                                   SingleStationForecastService calculator,
                                   RainfallScenarioService scenarios, ForecastHistoryService history) {
        this.jdbcTemplate = jdbcTemplate;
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
            relation.put("dataSource", calibration.get("data_source"));
            return relation;
        }
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT * FROM ss_fcst_params_calibration_config WHERE model_key = 'updown' AND status = 'SUCCESS' "
                        + "AND stcd = ? AND upstream_stcd = ? ORDER BY id DESC LIMIT 1",
                (rs, rowNum) -> calibrationRow(rs), request.getStcd(), request.getUpstreamStcd());
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "上下游模型尚未率定，请先执行上下游率定");
        }
        return rows.get(0);
    }

    public Map<String, Object> listRuns(String stcd, int limit) {
        if (blank(stcd)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 不能为空");
        }
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        return runPage("stcd = ?", stcd, limit);
    }

    public Map<String, Object> listModelRuns(String stcd, String modelKey, int limit) {
        if (blank(stcd) || blank(modelKey)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 和 modelKey 不能为空");
        }
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        return runPage("stcd = ? AND model_key = ?", new Object[]{stcd, modelKey.trim().toLowerCase()}, limit);
    }

    public Map<String, Object> getRun(long id) {
        List<Map<String, Object>> rows = jdbcTemplate.query("SELECT * FROM ss_fcst_forecast_run WHERE id = ?",
                (rs, rowNum) -> runRow(rs), id);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "预报运行记录不存在");
        }
        Map<String, Object> row = rows.get(0);
        List<String> stations = new ArrayList<>();
        stations.add((String) row.get("stcd"));
        if (row.get("upstreamStcd") != null) {
            stations.add((String) row.get("upstreamStcd"));
        }
        StationAccessGuard.checkStations(stations);
        row.put("result", parse((String) row.get("resultJson")));
        row.put("summary", parse((String) row.get("summaryJson")));
        row.put("request", parse((String) row.get("requestJson")));        row.remove("resultJson");
        row.remove("summaryJson");
        row.remove("requestJson");
        return row;
    }

    private Map<String, Object> runRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("modelKey", rs.getString("model_key"));
        row.put("stcd", rs.getString("stcd"));
        row.put("upstreamStcd", rs.getString("upstream_stcd"));
        row.put("scenarioId", rs.getObject("scenario_id") == null ? null : rs.getLong("scenario_id"));
        row.put("calibrationId", rs.getObject("calibration_id") == null ? null : rs.getLong("calibration_id"));
        row.put("runType", rs.getString("run_type"));
        row.put("status", rs.getString("status"));
        row.put("startTime", rs.getTimestamp("start_time").toLocalDateTime().toString());
        row.put("endTime", rs.getTimestamp("end_time").toLocalDateTime().toString());
        row.put("dataSource", rs.getString("data_source"));
        row.put("createTime", rs.getTimestamp("create_time").toLocalDateTime().toString());
        row.put("errorMessage", rs.getString("error_message"));
        row.put("resultJson", rs.getString("result_json"));
        row.put("summaryJson", rs.getString("summary_json"));
        row.put("requestJson", rs.getString("request_json"));
        row.put("metrics", parse(rs.getString("metrics_json")));
        return row;
    }

    private Map<String, Object> runPage(String where, Object arg, int limit) {
        return runPage(where, new Object[]{arg}, limit);
    }

    private Map<String, Object> runPage(String where, Object[] args, int limit) {
        List<Object> parameters = new ArrayList<>(Arrays.asList(args));
        parameters.add(Math.max(1, Math.min(limit <= 0 ? 20 : limit, 100)));
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT id, model_key, stcd, upstream_stcd, scenario_id, calibration_id, run_type, status, "
                        + "start_time, end_time, summary_json, metrics_json, data_source, create_time, error_message "
                        + "FROM ss_fcst_forecast_run WHERE " + where + " ORDER BY id DESC LIMIT ?",
                (rs, rowNum) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("modelKey", rs.getString("model_key"));
                    row.put("stcd", rs.getString("stcd"));
                    row.put("upstreamStcd", rs.getString("upstream_stcd"));
                    row.put("scenarioId", rs.getObject("scenario_id") == null ? null : rs.getLong("scenario_id"));
                    row.put("calibrationId", rs.getObject("calibration_id") == null ? null : rs.getLong("calibration_id"));
                    row.put("runType", rs.getString("run_type"));
                    row.put("status", rs.getString("status"));
                    row.put("startTime", rs.getTimestamp("start_time").toLocalDateTime().toString());
                    row.put("endTime", rs.getTimestamp("end_time").toLocalDateTime().toString());
                    row.put("summary", parse(rs.getString("summary_json")));
                    row.put("metrics", parse(rs.getString("metrics_json")));
                    row.put("dataSource", rs.getString("data_source"));
                    row.put("createTime", rs.getTimestamp("create_time").toLocalDateTime().toString());
                    row.put("errorMessage", rs.getString("error_message"));
                    return row;
                }, parameters.toArray());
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
            Number id = jdbcTemplate.queryForObject(
                    "INSERT INTO ss_fcst_forecast_run(model_key, stcd, upstream_stcd, scenario_id, calibration_id, run_type, "
                            + "status, start_time, end_time, request_json, result_json, summary_json, metrics_json, data_source, "
                            + "created_by, error_message) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?::jsonb, ?::jsonb, ?::jsonb, ?, ?, ?) RETURNING id",
                    Long.class, request.getModelKey(), request.getStcd(), emptyToNull(request.getUpstreamStcd()),
                    request.getScenarioId(), request.getCalibrationId(),
                    blank(request.getRunType()) ? "FORECAST" : request.getRunType(), status,
                    Timestamp.valueOf(start), Timestamp.valueOf(end), json(request), json(result), json(summary),
                    metrics == null ? null : json(metrics), result.get("dataSource") == null ? null : String.valueOf(result.get("dataSource")),
                    username(), error == null ? null : error.substring(0, Math.min(error.length(), 2000)));
            return id.longValue();
        } catch (RuntimeException persistenceError) {
            if ("SUCCESS".equals(status)) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "预报计算成功但运行记录保存失败", persistenceError);
            }
            return null;
        }
    }

    public Map<String, Object> calibration(long id) {
        List<Map<String, Object>> rows = jdbcTemplate.query("SELECT * FROM ss_fcst_params_calibration_config WHERE id = ?",
                (rs, rowNum) -> calibrationRow(rs), id);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "率定记录不存在");
        }
        Map<String, Object> row = rows.get(0);
        StationAccessGuard.checkStations(stations(row));
        row.put("params", jdbcTemplate.queryForList(
                "SELECT param_name AS name, param_value AS value, value_min AS min, value_max AS max FROM ss_fcst_params_calibration_detail WHERE calibration_id = ? ORDER BY id", id));
        return row;
    }

    public List<Map<String, Object>> calibrations(String stcd, String modelKey) {
        StationAccessGuard.checkStations(Collections.singletonList(stcd));
        List<Map<String, Object>> rows = jdbcTemplate.query("SELECT * FROM ss_fcst_params_calibration_config WHERE stcd = ? "
                        + "AND (? IS NULL OR model_key = ?) ORDER BY id DESC LIMIT 50",
                (rs, rowNum) -> calibrationRow(rs), stcd, modelKey, modelKey);
        for (Map<String, Object> row : rows) {
            StationAccessGuard.checkStations(stations(row));
        }
        return rows;
    }

    private Map<String, Object> calibrationRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("schemeName", rs.getString("scheme_name"));
        row.put("modelKey", rs.getString("model_key"));
        row.put("stcd", rs.getString("stcd"));
        row.put("upstreamStcd", rs.getString("upstream_stcd"));
        row.put("status", rs.getString("status"));
        row.put("dataSource", rs.getString("data_source"));
        row.put("metrics", parse(rs.getString("metrics_json")));
        row.put("convergence", parse(rs.getString("convergence_json")));
        row.put("errorMessage", rs.getString("error_message"));
        row.put("calibration_start", rs.getTimestamp("calibration_start"));
        row.put("calibration_end", rs.getTimestamp("calibration_end"));
        row.put("validation_start", rs.getTimestamp("validation_start"));
        row.put("validation_end", rs.getTimestamp("validation_end"));
        row.put("lag_hours", rs.getObject("lag_hours"));
        row.put("coefficient_a", rs.getObject("coefficient_a"));
        row.put("coefficient_b", rs.getObject("coefficient_b"));
        row.put("result_score", rs.getString("result_score"));
        return row;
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
