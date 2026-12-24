package com.bixww.forecast.singleforecast.service;

import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.forecast.singleforecast.dto.CalibrationRequest;
import com.bixww.forecast.singleforecast.dto.SingleStationForecastRequest;
import com.bixww.forecast.singleforecast.mapper.FcstCalibrationConfigMapper;
import com.bixww.forecast.singleforecast.mapper.FcstCalibrationDetailMapper;
import com.bixww.forecast.singleforecast.mapper.FcstForecastRunMapper;
import com.bixww.forecast.singleforecast.model.FcstCalibrationConfig;
import com.bixww.forecast.singleforecast.model.FcstCalibrationDetail;
import com.bixww.forecast.singleforecast.model.FcstForecastRun;
import com.bixww.sl.util.StationAccessGuard;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class ForecastCalibrationService {

    private final FcstCalibrationConfigMapper configMapper;
    private final FcstCalibrationDetailMapper detailMapper;
    private final FcstForecastRunMapper runMapper;
    private final ObjectMapper objectMapper;
    private final SingleStationForecastService calculator;
    private final ForecastHistoryService history;
    private final ForecastWorkflowService workflow;

    public ForecastCalibrationService(FcstCalibrationConfigMapper configMapper,
                                      FcstCalibrationDetailMapper detailMapper,
                                      FcstForecastRunMapper runMapper,
                                      ObjectMapper objectMapper,
                                      SingleStationForecastService calculator,
                                      ForecastHistoryService history, ForecastWorkflowService workflow) {
        this.configMapper = configMapper;
        this.detailMapper = detailMapper;
        this.runMapper = runMapper;
        this.objectMapper = objectMapper;
        this.calculator = calculator;
        this.history = history;
        this.workflow = workflow;
    }

    public Map<String, Object> calibrate(CalibrationRequest request) {
        validate(request);
        long id = insertConfig(request, "RUNNING", null, null, null, null);
        try {
            Map<String, Object> result;
            if ("updown".equals(request.getModelKey())) {
                result = calibrateUpdown(request, id);
            } else if ("muskingum".equals(request.getModelKey())) {
                result = calibrateMuskingum(request, id);
            } else {
                result = calibrateRainfallRunoff(request, id);
            }
            updateSuccess(id, result);
            return workflow.calibration(id);
        } catch (RuntimeException exception) {
            updateFailure(id, exception.getMessage());
            if (exception instanceof ResponseStatusException) {
                throw exception;
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "率定失败：" + exception.getMessage(), exception);
        }
    }

    private Map<String, Object> calibrateRainfallRunoff(CalibrationRequest request, long id) {
        LocalDateTime start = SingleStationTimeParser.required(request.getCalibrationStart(), "calibrationStart");
        LocalDateTime end = SingleStationTimeParser.required(request.getCalibrationEnd(), "calibrationEnd");
        LocalDateTime validationStart = SingleStationTimeParser.required(request.getValidationStart(), "validationStart");
        LocalDateTime validationEnd = SingleStationTimeParser.required(request.getValidationEnd(), "validationEnd");
        validatePeriod(start, end, validationStart, validationEnd);
        ForecastHistoryService.Series calibrationData = history.load(request.getStcd(), start, end);
        ForecastHistoryService.Series validationData = history.load(request.getStcd(), validationStart, validationEnd);
        if (!calibrationData.source.equals(validationData.source)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "率定期与检验期数据源必须一致，不能混用实测与演示样本");
        }
        String[] names = parameterNames(request.getModelKey());
        double[][] bounds = bounds(request, names);
        Map<String, Double> fixed = request.getParams() == null ? Collections.<String, Double>emptyMap() : request.getParams();
        int population = request.getPopulationSize() == null ? 12 : request.getPopulationSize();
        int generations = request.getGenerations() == null ? 20 : request.getGenerations();
        if (population < 4 || population > 60 || generations < 1 || generations > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "populationSize 需为 4-60，generations 需为 1-100");
        }
        Random random = new Random(request.getSeed() == null ? 20261130L : request.getSeed());
        double[][] individuals = new double[population][names.length];
        double[] fitness = new double[population];
        for (int i = 0; i < population; i++) {
            for (int j = 0; j < names.length; j++) {
                individuals[i][j] = randomInBounds(random, bounds[j][0], bounds[j][1]);
            }
            if (i == 0) {
                for (int j = 0; j < names.length; j++) {
                    individuals[i][j] = clamp(fixed.getOrDefault(names[j], individuals[i][j]), bounds[j][0], bounds[j][1]);
                }
            }
            fitness[i] = objective(request, calibrationData, individuals[i]);
        }
        List<Map<String, Object>> convergence = new ArrayList<>();
        for (int generation = 0; generation < generations; generation++) {
            double[][] next = new double[population][];
            double[] nextFitness = new double[population];
            for (int i = 0; i < population; i++) {
                int a = distinct(random, population, i);
                int b = distinct(random, population, i, a);
                int c = distinct(random, population, i, a, b);
                double[] mutant = new double[names.length];
                double[] trial = new double[names.length];
                int forced = random.nextInt(names.length);
                for (int j = 0; j < names.length; j++) {
                    mutant[j] = individuals[a][j] + 0.75 * (individuals[b][j] - individuals[c][j]);
                    double value = random.nextDouble() < 0.85 || j == forced
                            ? mutant[j] : individuals[i][j];
                    trial[j] = clamp(value, bounds[j][0], bounds[j][1]);
                }
                double trialFitness = objective(request, calibrationData, trial);
                if (trialFitness > fitness[i]) {
                    next[i] = trial;
                    nextFitness[i] = trialFitness;
                } else {
                    next[i] = individuals[i];
                    nextFitness[i] = fitness[i];
                }
            }
            individuals = next;
            fitness = nextFitness;
            int best = best(fitness);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("generation", generation + 1);
            point.put("nse", fitness[best]);
            point.put("evaluations", (generation + 1) * population);
            convergence.add(point);
        }
        int best = best(fitness);
        Map<String, Double> bestParams = new LinkedHashMap<>();
        for (int j = 0; j < names.length; j++) {
            bestParams.put(names[j], round(individuals[best][j]));
        }
        saveDetails(id, names, bestParams, bounds);
        double[] validationPrediction = evaluate(request, validationData, bestParams);
        Map<String, Object> calibrationMetrics = history.metrics(calibrationData.qArray,
                evaluate(request, calibrationData, bestParams));
        Map<String, Object> validationMetrics = history.metrics(validationData.qArray, validationPrediction);
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("calibration", calibrationMetrics);
        metrics.put("validation", validationMetrics);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("metrics", metrics);
        result.put("convergence", convergence);
        result.put("params", bestParams);
        result.put("dataSource", calibrationData.source);
        result.put("resultScore", round(((Number) calibrationMetrics.get("nse")).doubleValue()));
        result.put("validationSeries", validationSeries(request, validationData, bestParams, validationPrediction));
        persistValidationRun(request, id, result);
        return result;
    }

    private Map<String, Object> calibrateUpdown(CalibrationRequest request, long id) {
        LocalDateTime start = SingleStationTimeParser.required(request.getCalibrationStart(), "calibrationStart");
        LocalDateTime end = SingleStationTimeParser.required(request.getCalibrationEnd(), "calibrationEnd");
        LocalDateTime validationStart = SingleStationTimeParser.required(request.getValidationStart(), "validationStart");
        LocalDateTime validationEnd = SingleStationTimeParser.required(request.getValidationEnd(), "validationEnd");
        validatePeriod(start, end, validationStart, validationEnd);
        ForecastHistoryService.Relation relation = history.fitRelation(request.getUpstreamStcd(), request.getStcd(), start, end);
        ForecastHistoryService.Series calibrationUpstream = history.loadFlow(request.getUpstreamStcd(), start.minusHours(24), end);
        ForecastHistoryService.Series calibrationDownstream = history.loadFlow(request.getStcd(), start, end);
        ForecastHistoryService.Series validationUpstream = history.loadFlow(request.getUpstreamStcd(), validationStart.minusHours(24), validationEnd);
        ForecastHistoryService.Series validationDownstream = history.loadFlow(request.getStcd(), validationStart, validationEnd);
        String dataSource = consistentSource(relation.source, calibrationUpstream.source, calibrationDownstream.source,
                validationUpstream.source, validationDownstream.source);
        configMapper.updateUpdownCoefficients(id, relation.lagHours, relation.a, relation.b);
        Map<String, Double> params = new LinkedHashMap<>();
        params.put("lagHours", (double) relation.lagHours);
        params.put("a", relation.a);
        params.put("b", relation.b);
        saveDetails(id, new String[]{"lagHours", "a", "b"}, params,
                new double[][]{{0, 24}, {-10, 10}, {-1000, 1000}});
        Map<String, Object> calibrationMetrics = history.evaluateRelation(relation, calibrationUpstream, calibrationDownstream);
        Map<String, Object> validationMetrics = history.evaluateRelation(relation, validationUpstream, validationDownstream);
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("calibration", calibrationMetrics);
        metrics.put("validation", validationMetrics);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("metrics", metrics);
        result.put("convergence", Collections.singletonList(calibrationMetrics));
        result.put("params", params);
        result.put("dataSource", dataSource);
        result.put("resultScore", round(relation.nse));
        return result;
    }

    private Map<String, Object> calibrateMuskingum(CalibrationRequest request, long id) {
        LocalDateTime start = SingleStationTimeParser.required(request.getCalibrationStart(), "calibrationStart");
        LocalDateTime end = SingleStationTimeParser.required(request.getCalibrationEnd(), "calibrationEnd");
        LocalDateTime validationStart = SingleStationTimeParser.required(request.getValidationStart(), "validationStart");
        LocalDateTime validationEnd = SingleStationTimeParser.required(request.getValidationEnd(), "validationEnd");
        validatePeriod(start, end, validationStart, validationEnd);
        ForecastHistoryService.Series[] calibrationFlows = history.commonFlows(
                history.loadFlow(request.getUpstreamStcd(), start, end),
                history.loadFlow(request.getStcd(), start, end));
        ForecastHistoryService.Series[] validationFlows = history.commonFlows(
                history.loadFlow(request.getUpstreamStcd(), validationStart, validationEnd),
                history.loadFlow(request.getStcd(), validationStart, validationEnd));
        ForecastHistoryService.Series upstream = calibrationFlows[0];
        ForecastHistoryService.Series downstream = calibrationFlows[1];
        ForecastHistoryService.Series validationUpstream = validationFlows[0];
        ForecastHistoryService.Series validationDownstream = validationFlows[1];
        String dataSource = consistentSource(upstream.source, downstream.source, validationUpstream.source, validationDownstream.source);
        double kMin = bound(request, "K", 0.5, 0.5, 12);
        double kMax = bound(request, "K", 12, 0.5, 12);
        double xMin = bound(request, "X", 0, 0, 0.5);
        double xMax = bound(request, "X", 0.5, 0, 0.5);
        double bestK = kMin;
        double bestX = xMin;
        double bestNse = Double.NEGATIVE_INFINITY;
        List<Map<String, Object>> convergence = new ArrayList<>();
        int[] evaluation = {0};
        int[] unstable = {0};
        for (int stage = 0; stage < 2; stage++) {
            double centerK = bestK;
            double centerX = bestX;
            double kRadius = stage == 0 ? (kMax - kMin) / 2 : (kMax - kMin) / 48;
            double xRadius = stage == 0 ? (xMax - xMin) / 2 : (xMax - xMin) / 20;
            int kSamples = stage == 0 ? 49 : 17;
            int xSamples = stage == 0 ? 21 : 11;
            for (int i = 0; i < kSamples; i++) {
                double k = clamp(centerK - kRadius + 2 * kRadius * i / (kSamples - 1.0), kMin, kMax);
                for (int j = 0; j < xSamples; j++) {
                    double x = clamp(centerX - xRadius + 2 * xRadius * j / (xSamples - 1.0), xMin, xMax);
                    double nse;
                    try {
                        nse = ((Number) history.metrics(downstream.qArray,
                                history.routeMuskingum(upstream.qArray, k, x)).get("nse")).doubleValue();
                    } catch (ResponseStatusException unstableCandidate) {
                        unstable[0]++;
                        continue;
                    }
                    if (nse > bestNse) {
                        bestNse = nse;
                        bestK = k;
                        bestX = x;
                    }
                    evaluation[0]++;
                }
            }
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("stage", stage + 1);
            point.put("evaluation", evaluation[0]);
            point.put("unstableSkipped", unstable[0]);
            point.put("nse", bestNse);
            point.put("K", bestK);
            point.put("X", bestX);
            convergence.add(point);
        }
        if (!Double.isFinite(bestNse)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "马斯京根参数范围内没有稳定的候选组合");
        }
        Map<String, Double> params = new LinkedHashMap<>();
        params.put("K", round(bestK));
        params.put("X", round(bestX));
        saveDetails(id, new String[]{"K", "X"}, params, new double[][]{{kMin, kMax}, {xMin, xMax}});
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("calibration", history.metrics(downstream.qArray,
                history.routeMuskingum(upstream.qArray, params.get("K"), params.get("X"))));
        metrics.put("validation", history.metrics(validationDownstream.qArray,
                history.routeMuskingum(validationUpstream.qArray, params.get("K"), params.get("X"))));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("metrics", metrics);
        result.put("convergence", convergence);
        result.put("params", params);
        result.put("dataSource", dataSource);
        result.put("resultScore", round(((Number) ((Map<?, ?>) metrics.get("calibration")).get("nse")).doubleValue()));
        return result;
    }

    private String consistentSource(String... sources) {
        String source = sources[0];
        for (String candidate : sources) {
            if (!source.equals(candidate)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "上下游率定与检验的数据源必须一致，不能混用实测与演示样本");
            }
        }
        return source;
    }

    private double objective(CalibrationRequest request, ForecastHistoryService.Series series, double[] values) {
        try {
            double[] prediction = evaluate(request, series, vector(values, parameterNames(request.getModelKey())));
            double nse = ((Number) history.metrics(series.qArray, prediction).get("nse")).doubleValue();
            return Double.isFinite(nse) ? nse : Double.NEGATIVE_INFINITY;
        } catch (RuntimeException ignored) {
            return Double.NEGATIVE_INFINITY;
        }
    }

    private double[] evaluate(CalibrationRequest request, ForecastHistoryService.Series series, Map<String, Double> params) {
        if ("xaj".equals(request.getModelKey()) || "api".equals(request.getModelKey())) {
            double[] evaporation = new double[series.rainfallArray.length];
            Arrays.fill(evaporation, 1.2);
            return calculator.evaluate(request.getModelKey(), series.rainfallArray, evaporation,
                    request.getArea(), params)[1];
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持的率定模型");
    }

    private Map<String, Object> validationSeries(CalibrationRequest request, ForecastHistoryService.Series series,
                                                   Map<String, Double> params, double[] predicted) {
        SingleStationForecastRequest run = new SingleStationForecastRequest();
        run.setStcd(request.getStcd());
        run.setModelKey(request.getModelKey());
        run.setArea(request.getArea());
        run.setStartTime(series.times.get(0).toString());
        double[] evaporation = new double[series.rainfallArray.length];
        Arrays.fill(evaporation, 1.2);
        double[][] calculated = calculator.evaluate(request.getModelKey(), series.rainfallArray,
                evaporation, request.getArea(), params);
        return calculator.buildResult(series.times.get(0), series.rainfallArray, calculated[0], predicted, run);
    }

    private long insertConfig(CalibrationRequest request, String status, String score, String dataSource,
                              Map<String, Object> metrics, List<Map<String, Object>> convergence) {
        String now = LocalDateTime.now().toString();
        FcstCalibrationConfig config = new FcstCalibrationConfig();
        config.setSchemeName(request.getModelKey() + " 自动率定 " + request.getStcd());
        config.setModelKey(request.getModelKey());
        config.setStcd(request.getStcd());
        config.setUpstreamStcd(request.getUpstreamStcd());
        config.setResultScore(score);
        config.setStatus(status);
        config.setCalibrationStart(SingleStationTimeParser.required(request.getCalibrationStart(), "calibrationStart"));
        config.setCalibrationEnd(SingleStationTimeParser.required(request.getCalibrationEnd(), "calibrationEnd"));
        config.setValidationStart(SingleStationTimeParser.required(request.getValidationStart(), "validationStart"));
        config.setValidationEnd(SingleStationTimeParser.required(request.getValidationEnd(), "validationEnd"));
        config.setMetricsJson(metrics == null ? null : json(metrics));
        config.setConvergenceJson(convergence == null ? null : json(convergence));
        config.setDataSource(dataSource);
        config.setCreateTime(now);
        config.setUpdateTime(now);
        configMapper.insert(config);
        return config.getId();
    }

    private void updateSuccess(long id, Map<String, Object> result) {
        FcstCalibrationConfig config = new FcstCalibrationConfig();
        config.setId(id);
        config.setResultScore(String.valueOf(result.get("resultScore")));
        config.setDataSource(result.get("dataSource") == null ? null : String.valueOf(result.get("dataSource")));
        config.setMetricsJson(json(result.get("metrics")));
        config.setConvergenceJson(json(result.get("convergence")));
        config.setUpdateTime(LocalDateTime.now().toString());
        configMapper.updateSuccess(config);
    }

    private void updateFailure(long id, String message) {
        configMapper.updateFailure(id,
                message == null ? "未知错误" : message.substring(0, Math.min(message.length(), 2000)),
                LocalDateTime.now().toString());
    }

    private void saveDetails(long id, String[] names, Map<String, Double> params, double[][] bounds) {
        String now = LocalDateTime.now().toString();
        List<FcstCalibrationDetail> list = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            FcstCalibrationDetail detail = new FcstCalibrationDetail();
            detail.setCalibrationId(id);
            detail.setParamName(names[i]);
            detail.setParamValue(params.get(names[i]));
            detail.setValueMin(bounds[i][0]);
            detail.setValueMax(bounds[i][1]);
            detail.setSort(i + 1);
            detail.setCreateTime(now);
            detail.setUpdateTime(now);
            list.add(detail);
        }
        if (!list.isEmpty()) {
            detailMapper.insertBatch(list);
        }
    }

    private void persistValidationRun(CalibrationRequest request, long calibrationId, Map<String, Object> result) {
        Map<String, Object> series = (Map<String, Object>) result.get("validationSeries");
        Map<String, Object> summary = (Map<String, Object>) series.get("summary");
        FcstForecastRun run = new FcstForecastRun();
        run.setModelKey(request.getModelKey());
        run.setStcd(request.getStcd());
        run.setCalibrationId(calibrationId);
        run.setRunType("VALIDATION");
        run.setStatus("SUCCESS");
        run.setStartTime(SingleStationTimeParser.required(request.getValidationStart(), "validationStart"));
        run.setEndTime(SingleStationTimeParser.required(request.getValidationEnd(), "validationEnd"));
        run.setRequestJson(json(request));
        run.setResultJson(json(series));
        run.setSummaryJson(json(summary));
        run.setMetricsJson(json(result.get("metrics")));
        run.setDataSource(result.get("dataSource") == null ? null : String.valueOf(result.get("dataSource")));
        run.setCreatedBy(username());
        runMapper.insert(run);
        configMapper.updateRunId(calibrationId, run.getId());
    }

    private void validate(CalibrationRequest request) {
        if (request == null || request.getStcd() == null || request.getModelKey() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stcd 和 modelKey 不能为空");
        }
        request.setModelKey(request.getModelKey().trim().toLowerCase());
        if (!Arrays.asList("xaj", "api", "muskingum", "updown").contains(request.getModelKey())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持的率定模型：" + request.getModelKey());
        }
        List<String> stations = new ArrayList<>();
        stations.add(request.getStcd());
        if ("muskingum".equals(request.getModelKey()) || "updown".equals(request.getModelKey())) {
            if (request.getUpstreamStcd() == null || request.getUpstreamStcd().equals(request.getStcd())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "上下游模型需要不同的 upstreamStcd");
            }
            stations.add(request.getUpstreamStcd());
        } else if ("xaj".equals(request.getModelKey()) && (request.getArea() == null || request.getArea() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "新安江率定需要 area");
        }
        StationAccessGuard.checkStations(stations);
    }

    private void validatePeriod(LocalDateTime start, LocalDateTime end, LocalDateTime validationStart, LocalDateTime validationEnd) {
        if (!start.isBefore(end) || !validationStart.isBefore(validationEnd) || end.isAfter(validationStart)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "率定期必须早于独立检验期，且结束时间不能晚于下个时期开始时间");
        }
    }

    private double[][] bounds(CalibrationRequest request, String[] names) {
        double[][] defaults = "xaj".equals(request.getModelKey())
                ? new double[][]{{5, 50}, {30, 120}, {0.1, 0.6}, {5, 60}, {0.05, 0.7}, {0.05, 0.6}}
                : new double[][]{{0.3, 1}, {40, 160}, {0, 8}, {1, 18}, {40, 500}};
        double[][] result = new double[names.length][2];
        for (int i = 0; i < names.length; i++) {
            result[i][0] = bound(request, names[i], defaults[i][0], defaults[i][0], defaults[i][1]);
            result[i][1] = bound(request, names[i], defaults[i][1], defaults[i][0], defaults[i][1]);
            if (result[i][0] >= result[i][1]) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "参数 " + names[i] + " 最小值必须小于最大值");
            }
        }
        return result;
    }

    private double bound(CalibrationRequest request, String name, double defaultValue, double absoluteMin, double absoluteMax) {
        double[] custom = request.getParameterBounds() == null ? null : request.getParameterBounds().get(name);
        double value = custom == null || custom.length < 2 ? defaultValue : custom[defaultValue == absoluteMin ? 0 : 1];
        if (!Double.isFinite(value) || value < absoluteMin || value > absoluteMax) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "参数 " + name + " 率定边界超出有效范围");
        }
        return value;
    }

    private int distinct(Random random, int population, int... excluded) {
        int value;
        do {
            value = random.nextInt(population);
        } while (contains(excluded, value));
        return value;
    }

    private boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    private int best(double[] fitness) {
        int result = 0;
        for (int i = 1; i < fitness.length; i++) {
            if (fitness[i] > fitness[result]) {
                result = i;
            }
        }
        return result;
    }

    private Map<String, Double> vector(double[] values, String[] names) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (int i = 0; i < names.length; i++) {
            result.put(names[i], values[i]);
        }
        return result;
    }

    private String[] parameterNames(String model) {
        return "xaj".equals(model) ? new String[]{"WUM", "WLM", "B", "SM", "KG", "KSS"}
                : new String[]{"Ka", "Imm", "fc", "UH_Tp", "UH_Qp"};
    }

    private double randomInBounds(Random random, double min, double max) {
        return min + random.nextDouble() * (max - min);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double round(double value) {
        return Math.round(value * 1000000.0) / 1000000.0;
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "率定结果序列化失败", exception);
        }
    }

    private String username() {
        try {
            return SecurityUtils.getUser() == null ? null : SecurityUtils.getUser().getUsername();
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
