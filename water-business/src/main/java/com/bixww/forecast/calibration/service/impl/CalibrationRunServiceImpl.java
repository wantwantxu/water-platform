package com.bixww.forecast.calibration.service.impl;

import com.bixww.forecast.calibration.service.CalibrationRunService;
import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.dto.FcstRunRequest;
import com.bixww.forecast.objects.dto.FcstSaveContext;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.objects.service.SsFcstPlanParamsService;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.service.XajModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CalibrationRunServiceImpl implements CalibrationRunService {

    @Autowired
    private SsFcstPlanParamsService ssFcstPlanParamsService;
    @Autowired
    private XajModelService xajModelService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Override
    public int applyParamsToPlan(FcstRunRequest request) {
        if (request == null || request.getPlanId() == null || request.getParams() == null) {
            return 0;
        }
        Integer planId = request.getPlanId();
        Integer modelId = request.getModelId() != null ? request.getModelId() : ForecastModelType.XAJ.getId();
        List<SsFcstPlanParams> existing = ssFcstPlanParamsService.list(planId, modelId);
        int updated = 0;
        for (FcstRunRequest.ParamValue pv : request.getParams()) {
            if (pv.getParamName() == null || pv.getValue() == null) {
                continue;
            }
            SsFcstPlanParams matched = null;
            if (existing != null) {
                for (SsFcstPlanParams p : existing) {
                    if (pv.getParamName().equalsIgnoreCase(p.getParamsName())) {
                        matched = p;
                        break;
                    }
                }
            }
            if (matched != null) {
                matched.setParamsValue(String.valueOf(pv.getValue()));
                updated += ssFcstPlanParamsService.update(matched);
            } else {
                SsFcstPlanParams neu = new SsFcstPlanParams();
                neu.setPlanId(planId);
                neu.setModelId(modelId);
                neu.setParamsName(pv.getParamName());
                neu.setParamsValue(String.valueOf(pv.getValue()));
                updated += ssFcstPlanParamsService.save(neu);
            }
        }
        return updated;
    }

    @Override
    public Map<String, Object> runWithParams(FcstRunRequest request) {
        int applied = applyParamsToPlan(request);
        Map<String, Object> result = new HashMap<>();
        result.put("applied", applied);

        Integer modelId = request.getModelId() != null ? request.getModelId() : ForecastModelType.XAJ.getId();
        if (modelId == ForecastModelType.XAJ.getId()) {
            RunoffConcentrationResult runoff = xajModelService.runXajForecast(request.getPlanId());
            if (request.getObjectsId() != null) {
                runoff = xajModelService.enhanceWithRealisticBaseflow(request.getObjectsId(), runoff);
            }
            int saved = 0;
            if (request.getPersist() == null || Boolean.TRUE.equals(request.getPersist())) {
                FcstSaveContext ctx = new FcstSaveContext();
                ctx.setPlanId(request.getPlanId());
                ctx.setModelId(modelId);
                ctx.setObjectsId(request.getObjectsId());
                ctx.setResult(runoff);
                saved = ssFcstPlanResultsService.save(ctx);
            }
            double peak = 0;
            if (runoff != null && runoff.Q != null) {
                for (double q : runoff.Q) {
                    if (q > peak) peak = q;
                }
            }
            Map<String, Object> scores = new HashMap<>();
            scores.put("peakQ", peak);
            scores.put("length", runoff != null ? runoff.Length : 0);
            scores.put("appliedParams", applied);
            result.put("saved", saved);
            result.put("scores", scores);
        }
        return result;
    }

    @Override
    public Map<String, Object> autoTune(FcstRunRequest request) {
        // 简易自动率定：对可优化参数在 [min,max] 取中点写入，再运行模型
        if (request.getParams() != null) {
            for (FcstRunRequest.ParamValue pv : request.getParams()) {
                if (pv.getValue() == null && pv.getValueMin() != null && pv.getValueMax() != null) {
                    pv.setValue((pv.getValueMin() + pv.getValueMax()) / 2.0);
                } else if (pv.getValue() == null && pv.getValueMin() != null) {
                    pv.setValue(pv.getValueMin());
                }
            }
        }
        Map<String, Object> result = runWithParams(request);
        result.put("mode", "coarse-midpoint");
        result.put("message", "已按参数上下界中点写入方案并完成一次模拟运行（业务闭环演示）。正式环境可替换为 SCE-UA/PSO。");
        return result;
    }
}
