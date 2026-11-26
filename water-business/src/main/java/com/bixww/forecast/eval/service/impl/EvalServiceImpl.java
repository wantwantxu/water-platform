package com.bixww.forecast.eval.service.impl;

import com.bixww.forecast.eval.dto.EvaluationResult;
import com.bixww.forecast.eval.dto.FlowData;
import com.bixww.forecast.eval.service.EvalService;
import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.sl.conf.Sttp;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.sl.service.StRiverRService;
import com.bixww.sl.service.StRsvrRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EvalServiceImpl implements EvalService {

    @Autowired
    private StRiverRService stRiverRService;

    @Autowired
    private StRsvrRService stRsvrRService;

    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Autowired
    private SsFcstObjectsService ssFcstObjectsService;


    /**
     * 根据对象 ID 获取预报对象并进行评价
     */
    @Override
    public EvaluationResult evaluateForecast(String objectsId) {
        SsFcstObjects ssFcstObjects = ssFcstObjectsService.get(objectsId);
        if (ssFcstObjects == null) {
            throw new IllegalArgumentException("无法找到预报对象: " + objectsId);
        }

        String type = ssFcstObjects.getType();
        Sttp sttpType = Arrays.stream(Sttp.values())
                .filter(s -> s.getCode().equals(type))
                .findFirst()
                .orElse(null);

        if (sttpType == null) {
            throw new IllegalArgumentException("未知预报类型: " + type);
        }

        // 获取实测数据
        List<FlowData> observed;
        switch (sttpType) {
            case ZQ:
            case ZZ:
                RiverQueryParam riverQueryParam = new RiverQueryParam();
                riverQueryParam.setStcdList(Arrays.asList(objectsId));
                observed = stRiverRService.listHistoricalData(riverQueryParam).stream()
                        .map(r -> new FlowData(
                                r.getTm(),
                                r.getQ() != null ? r.getQ().doubleValue() : 0.0
                        ))
                        .collect(Collectors.toList());
                break;
            case RR:
                RsvrQueryParam rsvrQueryParam = new RsvrQueryParam();
                rsvrQueryParam.setStcdList(Arrays.asList(objectsId));
                observed = stRsvrRService.listHistoricalData(rsvrQueryParam).stream()
                        .map(r -> new FlowData(
                                r.getTm(),
                                r.getOtq() != null ? r.getOtq().doubleValue() : 0.0
                        ))
                        .collect(Collectors.toList());
                break;
            default:
                throw new UnsupportedOperationException("该类型暂不支持评价: " + type);
        }

        // 获取预报数据
        List<SsFcstPlanResults> forecastList = ssFcstPlanResultsService.list(objectsId);
        if (forecastList == null || forecastList.isEmpty()) {
            throw new IllegalArgumentException("未找到预报数据");
        }

        List<FlowData> forecast = forecastList.stream()
                .map(f -> new FlowData(f.getTm(), f.getQ()))
                .collect(Collectors.toList());

        // 校验长度是否一致
        if (observed.size() != forecast.size()) {
            throw new IllegalStateException("实测和预报数据长度不一致: observed="
                    + observed.size() + ", forecast=" + forecast.size());
        }

        // 调用已有方法计算评价指标
        return evaluateForecast(observed, forecast);
    }



    /**
     * 洪水预报评价（带时间列）
     */
    @Override
    public EvaluationResult evaluateForecast(List<FlowData> observed, List<FlowData> forecast) {
        if (observed == null || forecast == null || observed.size() != forecast.size() || observed.isEmpty()) {
            throw new IllegalArgumentException("实测和预测数据必须非空且长度相同");
        }

        int n = observed.size();
        double sumObs = 0, sumForecast = 0, sumSqDiff = 0;
        double sumObsMinusMeanSq = 0;
        double obsMean = observed.stream().mapToDouble(f -> f.getFlow() != null ? f.getFlow() : 0.0).average().orElse(0.0);

        double relErrorSum = 0;

        for (int i = 0; i < n; i++) {
            double o = observed.get(i).getFlow() != null ? observed.get(i).getFlow() : 0.0;
            double f = forecast.get(i).getFlow() != null ? forecast.get(i).getFlow() : 0.0;

            sumObs += o;
            sumForecast += f;

            double diff = f - o;
            sumSqDiff += diff * diff;
            sumObsMinusMeanSq += (o - obsMean) * (o - obsMean);

            if (o != 0) {
                relErrorSum += Math.abs(diff) / o;
            }
        }

        double rmse = Math.sqrt(sumSqDiff / n);
        double bias = (sumForecast - sumObs) / sumObs;
        double relError = relErrorSum / n;
        double nse = 1 - sumSqDiff / sumObsMinusMeanSq;

        return new EvaluationResult(rmse, bias, relError, nse);
    }

}
