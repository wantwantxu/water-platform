package com.bixww.forecast.xaj.controller;

import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.dto.FcstRunRequest;
import com.bixww.forecast.objects.dto.FcstSaveContext;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.service.XajModelService;
import com.bixww.common.vo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "新安江预报模型", description = "新安江预报模型")
@RequestMapping(value = "/forecast/xaj")
public class FcstXajModelController {

    @Autowired
    private XajModelService xajModelService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    @Operation(summary = "运行新安江预报并落库")
    @PostMapping("/run")
    public CommonResult<Map<String, Object>> run(@RequestBody FcstRunRequest request) {
        if (request.getPlanId() == null) {
            return CommonResult.failed("planId 不能为空");
        }
        String objectsId = request.getObjectsId();
        RunoffConcentrationResult result = xajModelService.runXajForecast(request.getPlanId());
        if (objectsId != null && !objectsId.isEmpty()) {
            result = xajModelService.enhanceWithRealisticBaseflow(objectsId, result);
        }
        int saved = 0;
        if (request.getPersist() == null || Boolean.TRUE.equals(request.getPersist())) {
            FcstSaveContext context = new FcstSaveContext();
            context.setPlanId(request.getPlanId());
            context.setModelId(request.getModelId() != null ? request.getModelId() : ForecastModelType.XAJ.getId());
            context.setObjectsId(objectsId);
            context.setResult(result);
            saved = ssFcstPlanResultsService.save(context);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("saved", saved);
        data.put("length", result != null ? result.Length : 0);
        data.put("q", result != null ? result.Q : null);
        return CommonResult.success(data);
    }
}
