package com.bixww.forecast.singleforecast.controller;

import com.bixww.common.vo.CommonResult;
import com.bixww.forecast.singleforecast.dto.CalibrationRequest;
import com.bixww.forecast.singleforecast.dto.RainfallScenarioRequest;
import com.bixww.forecast.singleforecast.dto.SingleStationForecastRequest;
import com.bixww.forecast.singleforecast.service.ForecastCalibrationService;
import com.bixww.forecast.singleforecast.service.ForecastWorkflowService;
import com.bixww.forecast.singleforecast.service.RainfallScenarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/forecast/single")
@Tag(name = "单站预报", description = "模拟雨量、历史率定、模型预报与上下游演进")
public class SingleStationForecastController {

    private final ForecastWorkflowService workflow;
    private final ForecastCalibrationService calibration;
    private final RainfallScenarioService scenarios;

    public SingleStationForecastController(ForecastWorkflowService workflow, ForecastCalibrationService calibration,
                                           RainfallScenarioService scenarios) {
        this.workflow = workflow;
        this.calibration = calibration;
        this.scenarios = scenarios;
    }

    @PostMapping("/run")
    @Operation(summary = "执行单站预报并保存运行记录")
    public CommonResult<Map<String, Object>> run(@RequestBody SingleStationForecastRequest request) {
        return CommonResult.success(workflow.run(request));
    }

    @PostMapping("/scenarios/generate")
    @Operation(summary = "生成确定性模拟雨量并入库")
    public CommonResult<Map<String, Object>> generateScenario(@RequestBody RainfallScenarioRequest request) {
        return CommonResult.success(scenarios.generate(request));
    }

    @GetMapping("/scenarios")
    @Operation(summary = "查询站点模拟雨量情景")
    public CommonResult<List<Map<String, Object>>> scenarios(@RequestParam String stcd,
                                                             @RequestParam(required = false) Integer limit) {
        return CommonResult.success(scenarios.list(stcd, limit == null ? 20 : limit));
    }

    @GetMapping("/scenarios/{id}")
    @Operation(summary = "读取数据库中已保存的雨量过程")
    public CommonResult<Map<String, Object>> scenario(@PathVariable long id) {
        return CommonResult.success(scenarios.get(id));
    }

    @PostMapping("/calibrate")
    @Operation(summary = "使用历史数据率定并执行独立检验")
    public CommonResult<Map<String, Object>> calibrate(@RequestBody CalibrationRequest request) {
        return CommonResult.success(calibration.calibrate(request));
    }

    @GetMapping("/calibrations")
    @Operation(summary = "查询率定记录")
    public CommonResult<List<Map<String, Object>>> calibrations(@RequestParam String stcd,
                                                                @RequestParam(required = false) String modelKey) {
        return CommonResult.success(workflow.calibrations(stcd, modelKey));
    }

    @GetMapping("/calibrations/{id}")
    @Operation(summary = "读取率定参数与效率指标")
    public CommonResult<Map<String, Object>> calibration(@PathVariable long id) {
        return CommonResult.success(workflow.calibration(id));
    }

    @GetMapping("/runs")
    @Operation(summary = "查询站点预报历史")
    public CommonResult<Map<String, Object>> runs(@RequestParam String stcd,
                                                  @RequestParam(required = false) String modelKey,
                                                  @RequestParam(required = false) Integer limit) {
        if (modelKey == null || modelKey.trim().isEmpty()) {
            return CommonResult.success(workflow.listRuns(stcd, limit == null ? 20 : limit));
        }
        return CommonResult.success(workflow.listModelRuns(stcd, modelKey, limit == null ? 20 : limit));
    }

    @GetMapping("/runs/{id}")
    @Operation(summary = "读取预报运行明细")
    public CommonResult<Map<String, Object>> run(@PathVariable long id) {
        return CommonResult.success(workflow.getRun(id));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public CommonResult<Void> handleValidation(ResponseStatusException exception) {
        return CommonResult.failed(exception.getReason());
    }
}
