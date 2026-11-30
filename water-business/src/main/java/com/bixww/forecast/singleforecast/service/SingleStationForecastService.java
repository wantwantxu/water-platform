package com.bixww.forecast.singleforecast.service;

import com.bixww.forecast.api.utils.RainfallRunoffNash;
import com.bixww.forecast.singleforecast.dto.SingleStationForecastRequest;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.hydrologicalModel.XajModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SingleStationForecastService {

    private static final DateTimeFormatter INPUT_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter OUTPUT_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Map<String, Object> run(SingleStationForecastRequest request) {
        double[] rain = validatedRainfall(request);
        double[] evaporation = request.getEvaporation() == null ? null : doubles(request.getEvaporation(), "evaporation");
        double[][] result = evaluate(request.getModelKey(), rain, evaporation, request.getArea(), request.getParams());
        double[] q = result[1];
        double baseFlow = optionalNumber(request.getBaseFlow(), "baseFlow", 0);
        if (baseFlow < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "baseFlow 不能小于 0");
        }
        for (int i = 0; i < q.length; i++) {
            q[i] += baseFlow * Math.pow(0.98, i);
        }
        return buildResult(parseStart(request.getStartTime()), rain, result[0], q, request);
    }

    public double[] validatedRainfall(SingleStationForecastRequest request) {
        if (request == null || request.getRainfall() == null || request.getRainfall().isEmpty()
                || request.getRainfall().size() > 720) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "降雨过程长度必须为 1-720 个小时");
        }
        return doubles(request.getRainfall(), "rainfall");
    }

    public double[][] evaluate(String modelKey, double[] rain, double[] evaporation, Double area,
                               Map<String, Double> params) {
        Map<String, Double> values = params == null ? Collections.<String, Double>emptyMap() : params;
        if (evaporation == null) {
            evaporation = new double[rain.length];
        }
        if (evaporation.length != rain.length) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "蒸发过程必须与降雨过程等长");
        }
        String model = modelKey == null ? "" : modelKey.trim().toLowerCase();
        if ("xaj".equals(model)) {
            if (area == null || !Double.isFinite(area) || area <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "area 必须大于 0");
            }
            return runXaj(rain, evaporation, area, values);
        }
        if ("api".equals(model)) {
            return runApi(rain, values);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持的产流模型：" + model);
    }

    private double[][] runXaj(double[] rain, double[] evaporation, double area,
                              Map<String, Double> params) {
        double wum = number(params, "WUM", 20);
        double wlm = number(params, "WLM", 70);
        double wdm = number(params, "WDM", 45);
        double b = number(params, "B", 0.3);
        double imp = number(params, "IMP", 0.02);
        double kss = number(params, "KSS", 0.38);
        double kg = number(params, "KG", 0.32);
        double s0 = number(params, "S0", 8);
        double sm = number(params, "SM", 32);
        double ex = number(params, "EX", 1.2);
        double k = number(params, "K", 0.92);
        double c = number(params, "C", 0.16);
        double ci = number(params, "CI", 0.82);
        double cg = number(params, "CG", 0.98);
        if (wum <= 0 || wlm <= 0 || wdm <= 0 || b <= 0 || imp < 0 || imp >= 1
                || kss <= 0 || kg <= 0 || kss + kg >= 1 || s0 < 0 || s0 > sm
                || sm <= 0 || ex <= 0 || k <= 0 || c < 0 || c > 1
                || ci <= 0 || ci > 1 || cg <= 0 || cg > 1
                || number(params, "QRSS0", 80) < 0 || number(params, "QRG0", 120) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "新安江模型参数超出有效范围");
        }
        XajModel model = new XajModel();
        model.SetSoilWaterStorageParam(wum, wlm, wdm)
                .SetEvapotranspirationParam(k, c)
                .SetRunoffGenerationParam(b, imp)
                .SetSourcePartitionParam(sm, ex, kss, kg)
                .SetRunoffConcentrationParam(ci, cg, area);
        double wu0 = bounded(number(params, "WU0", 12), 0, wum, "WU0");
        double wl0 = bounded(number(params, "WL0", 48), 0, wlm, "WL0");
        double wd0 = bounded(number(params, "WD0", 40), 0, wdm, "WD0");
        RunoffConcentrationResult result = model.ComputeRunoffGeneration(rain, evaporation, wu0, wl0, wd0)
                .ComputeSourcePartition(s0, 1)
                .ComputeRunoffConcentration(number(params, "QRSS0", 80), number(params, "QRG0", 120), 1)
                .GetResult();
        double[] netRain = new double[rain.length];
        double previousWater = wu0 + wl0 + wd0;
        for (int i = 0; i < rain.length; i++) {
            double water = model.GetRunoffGenerationResult().W[i];
            netRain[i] = Math.max(0, model.GetRunoffGenerationResult().R[i] + water - previousWater);
            previousWater = water;
        }
        return new double[][]{netRain, result.Q};
    }

    private double[][] runApi(double[] rain, Map<String, Double> params) {
        double ka = bounded(number(params, "Ka", 0.88), 0, 1, "Ka");
        double imm = number(params, "Imm", 115);
        double fc = number(params, "fc", 2.4);
        double tp = number(params, "UH_Tp", 6);
        double qp = number(params, "UH_Qp", 215);
        if (imm <= 0 || fc < 0 || tp <= 0 || qp <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "API 模型参数超出有效范围");
        }
        double pa = number(params, "Pa0", 42.5);
        if (pa < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "API 模型参数超出有效范围");
        }
        double[] netRain = new double[rain.length];
        for (int i = 0; i < rain.length; i++) {
            double antecedent = Math.min(imm, pa * ka);
            double available = Math.max(0, rain[i] - fc);
            netRain[i] = available <= 0 ? 0 : available * available / (available + antecedent);
            pa = Math.min(imm, antecedent + rain[i]);
        }
        double[] iuh = RainfallRunoffNash.nashIUH(3, tp / 2, 1, rain.length);
        for (int i = 0; i < iuh.length; i++) {
            iuh[i] *= qp / 10;
        }
        double[] convolved = RainfallRunoffNash.convolve(netRain, iuh, 1);
        double[] q = new double[rain.length];
        System.arraycopy(convolved, 0, q, 0, q.length);
        return new double[][]{netRain, q};
    }

    public Map<String, Object> buildResult(LocalDateTime start, double[] rain, double[] netRain,
                                            double[] q, SingleStationForecastRequest request) {
        List<Map<String, Object>> series = new ArrayList<>();
        double warnQ = optionalNumber(request.getWarnQ(), "warnQ", 0);
        double guarQ = optionalNumber(request.getGuarQ(), "guarQ", warnQ * 1.4);
        int peakIndex = 0;
        double volume = 0;
        double runoffDepth = 0;
        int overHours = 0;
        for (int i = 0; i < q.length; i++) {
            if (q[i] > q[peakIndex]) {
                peakIndex = i;
            }
            volume += q[i] * 3600;
            runoffDepth += netRain[i];
            if (warnQ > 0 && q[i] >= warnQ) {
                overHours++;
            }
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("step", i + 1);
            point.put("tm", start.plusHours(i).format(OUTPUT_TIME));
            point.put("rain", round(rain[i]));
            point.put("netRain", round(netRain[i]));
            point.put("q", round(q[i]));
            point.put("z", null);
            point.put("status", guarQ > 0 && q[i] >= guarQ ? "超保证"
                    : warnQ > 0 && q[i] >= warnQ ? "超警戒" : "正常");
            series.add(point);
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("peakQ", round(q[peakIndex]));
        summary.put("peakTime", series.get(peakIndex).get("tm").toString().substring(5));
        summary.put("peakStep", peakIndex + 1);
        summary.put("totalVol", round(volume / 10000));
        summary.put("runoffDepth", round(runoffDepth));
        summary.put("overHours", overHours);
        summary.put("warnQ", round(warnQ));
        summary.put("warnLevel", guarQ > 0 && q[peakIndex] >= guarQ ? "红色预警 (超保证)"
                : warnQ > 0 && q[peakIndex] >= warnQ ? "黄色预警 (超警戒)" : "蓝色提示");
        summary.put("advice", warnQ > 0 && q[peakIndex] >= warnQ
                ? "建议提前开启泄洪底孔预泄" : "维持常规调度监视");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("series", series);
        result.put("summary", summary);
        return result;
    }

    public LocalDateTime parseStart(String value) {
        if (value == null || value.trim().isEmpty()) {
            return LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }
        try {
            return LocalDateTime.parse(value.trim(), INPUT_TIME);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startTime 格式必须为 yyyy-MM-dd HH:mm");
        }
    }

    private double[] doubles(List<Double> values, String name) {
        double[] result = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            Double value = values.get(i);
            if (value == null || !Double.isFinite(value) || value < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 包含无效数值");
            }
            result[i] = value;
        }
        return result;
    }

    private double number(Map<String, Double> params, String key, double defaultValue) {
        Double value = params.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!Double.isFinite(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "参数 " + key + " 必须为有限数值");
        }
        return value;
    }

    private double optionalNumber(Double value, String name, double defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (!Double.isFinite(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " 必须为有限数值");
        }
        return value;
    }

    private double bounded(double value, double min, double max, String name) {
        if (value < min || value > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "参数 " + name + " 超出有效范围");
        }
        return value;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
