package com.bixww.forecast.singleforecast.service;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ForecastHistoryService {

    private final JdbcTemplate jdbcTemplate;

    public ForecastHistoryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Series load(String stcd, LocalDateTime start, LocalDateTime end) {
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT p.tm, p.drp AS rainfall, r.q, r.z FROM st_pptn_r p "
                        + "JOIN st_river_r r ON r.stcd = p.stcd AND r.tm = p.tm "
                        + "WHERE p.stcd = ? AND p.intv = 1 AND p.tm >= ? AND p.tm < ? "
                        + "AND p.drp IS NOT NULL AND r.q IS NOT NULL ORDER BY p.tm",
                (rs, rowNum) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("tm", rs.getTimestamp("tm").toLocalDateTime());
                    row.put("rainfall", rs.getBigDecimal("rainfall").doubleValue());
                    row.put("q", rs.getBigDecimal("q").doubleValue());
                    java.math.BigDecimal z = rs.getBigDecimal("z");
                    row.put("z", z == null ? null : z.doubleValue());
                    return row;
                }, stcd, start, end);
        if (rows.size() >= 48) {
            return toSeries(rows, "OBSERVED");
        }
        if (!stcd.endsWith("_DEMO")) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "实测小时雨量与流量对齐数据不足 48 条，且该站没有可用的演示历史样本");
        }
        rows = jdbcTemplate.query(
                "SELECT tm, rainfall, q, z FROM ss_fcst_history_sample WHERE stcd = ? AND tm >= ? AND tm < ? "
                        + "AND rainfall IS NOT NULL AND q IS NOT NULL ORDER BY tm",
                (rs, rowNum) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("tm", rs.getTimestamp("tm").toLocalDateTime());
                    row.put("rainfall", rs.getBigDecimal("rainfall").doubleValue());
                    row.put("q", rs.getBigDecimal("q").doubleValue());
                    java.math.BigDecimal z = rs.getBigDecimal("z");
                    row.put("z", z == null ? null : z.doubleValue());
                    return row;
                }, stcd, start, end);
        if (rows.size() < 48) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "历史样本不足 48 条");
        }
        return toSeries(rows, "SYNTHETIC_DEMO");
    }

    public Series loadFlow(String stcd, LocalDateTime start, LocalDateTime end) {
        List<Map<String, Object>> rows = jdbcTemplate.query(
                "SELECT tm, q FROM st_river_r WHERE stcd = ? AND tm >= ? AND tm < ? AND q IS NOT NULL ORDER BY tm",
                (rs, rowNum) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("tm", rs.getTimestamp("tm").toLocalDateTime());
                    row.put("q", rs.getBigDecimal("q").doubleValue());
                    return row;
                }, stcd, start, end);
        if (rows.size() >= 48) {
            return toSeries(rows, "OBSERVED");
        }
        if (!stcd.endsWith("_DEMO")) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "实测上下游流量对齐数据不足 48 条");
        }
        rows = jdbcTemplate.query(
                "SELECT tm, q FROM ss_fcst_history_sample WHERE stcd = ? AND tm >= ? AND tm < ? AND q IS NOT NULL ORDER BY tm",
                (rs, rowNum) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("tm", rs.getTimestamp("tm").toLocalDateTime());
                    row.put("q", rs.getBigDecimal("q").doubleValue());
                    return row;
                }, stcd, start, end);
        if (rows.size() < 48) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "上下游历史样本不足 48 条");
        }
        return toSeries(rows, "SYNTHETIC_DEMO");
    }

    public Series[] commonFlows(Series upstream, Series downstream) {
        Map<LocalDateTime, Double> upstreamValues = new LinkedHashMap<>();
        for (int i = 0; i < upstream.times.size(); i++) {
            upstreamValues.put(upstream.times.get(i), upstream.q.get(i));
        }
        Series alignedUpstream = new Series();
        Series alignedDownstream = new Series();
        alignedUpstream.source = upstream.source.equals(downstream.source) ? upstream.source : "MIXED";
        alignedDownstream.source = alignedUpstream.source;
        for (int i = 0; i < downstream.times.size(); i++) {
            Double inflow = upstreamValues.get(downstream.times.get(i));
            if (inflow != null) {
                alignedUpstream.times.add(downstream.times.get(i));
                alignedUpstream.q.add(inflow);
                alignedDownstream.times.add(downstream.times.get(i));
                alignedDownstream.q.add(downstream.q.get(i));
            }
        }
        alignedUpstream.qArray = toArray(alignedUpstream.q);
        alignedDownstream.qArray = toArray(alignedDownstream.q);
        if (alignedUpstream.qArray.length < 48) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "上下游共同流量样本不足 48 条");
        }
        return new Series[]{alignedUpstream, alignedDownstream};
    }

    public Map<String, Object> metrics(double[] observed, double[] simulated) {
        if (observed.length != simulated.length || observed.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "效率评估序列长度不一致：实测 " + observed.length + "，模拟 " + simulated.length);
        }
        for (int i = 0; i < observed.length; i++) {
            if (!Double.isFinite(observed[i]) || !Double.isFinite(simulated[i])) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "效率评估序列包含无效数值");
            }
        }
        double obsMean = 0;
        double simMean = 0;
        for (int i = 0; i < observed.length; i++) {
            obsMean += observed[i];
            simMean += simulated[i];
        }
        obsMean /= observed.length;
        simMean /= observed.length;
        double sse = 0;
        double sst = 0;
        double product = 0;
        double simSquares = 0;
        double obsSquares = 0;
        double obsSum = 0;
        double simSum = 0;
        double obsPeak = observed[0];
        double simPeak = simulated[0];
        for (int i = 0; i < observed.length; i++) {
            double error = simulated[i] - observed[i];
            sse += error * error;
            sst += Math.pow(observed[i] - obsMean, 2);
            product += (simulated[i] - simMean) * (observed[i] - obsMean);
            simSquares += Math.pow(simulated[i] - simMean, 2);
            obsSquares += Math.pow(observed[i] - obsMean, 2);
            obsSum += observed[i];
            simSum += simulated[i];
            obsPeak = Math.max(obsPeak, observed[i]);
            simPeak = Math.max(simPeak, simulated[i]);
        }
        if (sst == 0 || simSquares == 0 || obsSquares == 0 || obsMean == 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "效率指标无法计算：实测与模拟序列必须具有非零方差和非零均值");
        }
        double nse = 1 - sse / sst;
        double alpha = Math.sqrt(simSquares / observed.length) / Math.sqrt(obsSquares / observed.length);
        double beta = (simSum / observed.length) / obsMean;
        double correlation = product / Math.sqrt(simSquares * obsSquares);
        double kge = 1 - Math.sqrt(Math.pow(correlation - 1, 2) + Math.pow(alpha - 1, 2) + Math.pow(beta - 1, 2));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("nse", finite(nse));
        result.put("kge", finite(kge));
        result.put("rmse", Math.sqrt(sse / observed.length));
        result.put("peakErrorPercent", obsPeak == 0 ? 0 : (simPeak - obsPeak) / obsPeak * 100);
        result.put("volumeBiasPercent", obsSum == 0 ? 0 : (simSum - obsSum) / obsSum * 100);
        result.put("samples", observed.length);
        return result;
    }

    public Relation fitRelation(String upstreamStcd, String downstreamStcd, LocalDateTime start, LocalDateTime end) {
        Series upstream = loadFlow(upstreamStcd, start.minusHours(24), end);
        Series downstream = loadFlow(downstreamStcd, start, end);
        Map<LocalDateTime, Double> values = new LinkedHashMap<>();
        for (int i = 0; i < upstream.times.size(); i++) {
            values.put(upstream.times.get(i), upstream.q.get(i));
        }
        double bestScore = Double.NEGATIVE_INFINITY;
        int bestLag = 0;
        double bestA = 1;
        double bestB = 0;
        for (int lag = 0; lag <= 24; lag++) {
            List<Double> x = new ArrayList<>();
            List<Double> y = new ArrayList<>();
            for (int i = 0; i < downstream.times.size(); i++) {
                Double up = values.get(downstream.times.get(i).minusHours(lag));
                if (up != null) {
                    x.add(up);
                    y.add(downstream.q.get(i));
                }
            }
            if (x.size() < 48) {
                continue;
            }
            double[] xs = new double[x.size()];
            double[] ys = new double[y.size()];
            for (int i = 0; i < xs.length; i++) {
                xs[i] = x.get(i);
                ys[i] = y.get(i);
            }
            double[] regression = regression(xs, ys);
            double[] predicted = new double[xs.length];
            for (int i = 0; i < xs.length; i++) {
                predicted[i] = regression[0] * xs[i] + regression[1];
            }
            double nse = ((Number) metrics(ys, predicted).get("nse")).doubleValue();
            if (nse > bestScore) {
                bestScore = nse;
                bestLag = lag;
                bestA = regression[0];
                bestB = regression[1];
            }
        }
        if (!Double.isFinite(bestScore)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "上下游没有足够的同时段历史数据");
        }
        Relation relation = new Relation();
        relation.lagHours = bestLag;
        relation.a = bestA;
        relation.b = bestB;
        relation.nse = bestScore;
        relation.source = upstream.source.equals(downstream.source) ? upstream.source : "MIXED";
        return relation;
    }

    public Map<String, Object> evaluateRelation(Relation relation, Series upstream, Series downstream) {
        Map<LocalDateTime, Double> values = new LinkedHashMap<>();
        for (int i = 0; i < upstream.times.size(); i++) {
            values.put(upstream.times.get(i), upstream.q.get(i));
        }
        List<Double> observed = new ArrayList<>();
        List<Double> predicted = new ArrayList<>();
        for (int i = 0; i < downstream.times.size(); i++) {
            Double inflow = values.get(downstream.times.get(i).minusHours(relation.lagHours));
            if (inflow != null) {
                observed.add(downstream.q.get(i));
                predicted.add(relation.a * inflow + relation.b);
            }
        }
        if (observed.size() < 48) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "上下游关系检验需要至少 48 条对齐流量");
        }
        double[] observedArray = new double[observed.size()];
        double[] predictedArray = new double[predicted.size()];
        for (int i = 0; i < observed.size(); i++) {
            observedArray[i] = observed.get(i);
            predictedArray[i] = predicted.get(i);
        }
        return metrics(observedArray, predictedArray);
    }

    public static double[] regression(double[] x, double[] y) {
        double meanX = 0;
        double meanY = 0;
        for (int i = 0; i < x.length; i++) {
            meanX += x[i];
            meanY += y[i];
        }
        meanX /= x.length;
        meanY /= y.length;
        double covariance = 0;
        double variance = 0;
        for (int i = 0; i < x.length; i++) {
            covariance += (x[i] - meanX) * (y[i] - meanY);
            variance += Math.pow(x[i] - meanX, 2);
        }
        double a = variance == 0 ? 0 : covariance / variance;
        return new double[]{a, meanY - a * meanX};
    }

    public static double[] routeMuskingum(double[] inflow, double k, double x) {
        if (inflow.length == 0 || !Double.isFinite(k) || k <= 0 || !Double.isFinite(x) || x < 0 || x > 0.5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "马斯京根参数需满足 K>0、0<=X<=0.5");
        }
        for (double value : inflow) {
            if (!Double.isFinite(value) || value < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "马斯京根入流包含无效数值");
            }
        }
        double dt = 1.0;
        double denominator = k - k * x + dt / 2;
        double c0 = (-k * x + dt / 2) / denominator;
        double c1 = (k * x + dt / 2) / denominator;
        double c2 = (k - k * x - dt / 2) / denominator;
        double[] outflow = new double[inflow.length];
        outflow[0] = inflow[0];
        for (int i = 1; i < inflow.length; i++) {
            outflow[i] = c0 * inflow[i] + c1 * inflow[i - 1] + c2 * outflow[i - 1];
            if (!Double.isFinite(outflow[i]) || outflow[i] < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "马斯京根演进不稳定，请增大 K 或减小 X");
            }
        }
        return outflow;
    }

    private Series toSeries(List<Map<String, Object>> rows, String source) {
        Series series = new Series();
        series.source = source;
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            LocalDateTime time = (LocalDateTime) row.get("tm");
            double flow = ((Number) row.get("q")).doubleValue();
            if (i > 0 && !series.times.get(i - 1).plusHours(1).equals(time)) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "历史数据不是连续逐小时序列：" + series.times.get(i - 1) + " 至 " + time);
            }
            if (!Double.isFinite(flow) || flow < 0
                    || (row.get("rainfall") != null && (((Number) row.get("rainfall")).doubleValue() < 0
                    || !Double.isFinite(((Number) row.get("rainfall")).doubleValue())))) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "历史数据包含无效雨量或流量");
            }
            series.times.add(time);
            series.q.add(flow);
            if (row.get("rainfall") != null) {
                series.rainfall.add(((Number) row.get("rainfall")).doubleValue());
            }
        }
        series.qArray = toArray(series.q);
        series.rainfallArray = toArray(series.rainfall);
        return series;
    }

    private double[] toArray(List<Double> values) {
        double[] result = new double[values.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    private double finite(double value) {
        return Double.isFinite(value) ? value : Double.NaN;
    }

    public static class Series {
        public String source;
        public List<LocalDateTime> times = new ArrayList<>();
        public List<Double> q = new ArrayList<>();
        public List<Double> rainfall = new ArrayList<>();
        public double[] qArray;
        public double[] rainfallArray;
    }

    public static class Relation {
        public int lagHours;
        public double a;
        public double b;
        public double nse;
        public String source;
    }
}
