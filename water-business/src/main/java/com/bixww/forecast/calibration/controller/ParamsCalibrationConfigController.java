package com.bixww.forecast.calibration.controller;

import com.bixww.forecast.calibration.dto.ParamsCalibrationConfigDTO;
import com.bixww.forecast.calibration.service.CalibrationRunService;
import com.bixww.forecast.calibration.service.SsFcstParamsCalibrationConfigService;
import com.bixww.forecast.objects.dto.FcstRunRequest;
import com.bixww.common.vo.CommonResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/forecast/paramsCalibrationConfig")
@RequiredArgsConstructor
public class ParamsCalibrationConfigController {

    private final SsFcstParamsCalibrationConfigService ssFcstParamsCalibrationConfigService;
    private final CalibrationRunService calibrationRunService;

    /** 查询所有方案 */
    @GetMapping("/list")
    public CommonResult<List<ParamsCalibrationConfigDTO>> list() {
        return CommonResult.success(ssFcstParamsCalibrationConfigService.listAll());
    }

    /** 新增方案 */
    @PostMapping("/saveOrUpdate")
    public CommonResult<Boolean> saveOrUpdate(@RequestBody ParamsCalibrationConfigDTO dto) throws Exception {
        Integer id = dto.getId();
        if(null != id) {
            return CommonResult.success(ssFcstParamsCalibrationConfigService.update(dto));
        }
        return CommonResult.success(ssFcstParamsCalibrationConfigService.save(dto));
    }

    /** 删除方案 */
    @DeleteMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable Long id) {
        return CommonResult.success(ssFcstParamsCalibrationConfigService.removeById(id));
    }

    /** 将率定参数应用到预报方案并运行模型 */
    @PostMapping("/run")
    public CommonResult<Map<String, Object>> run(@RequestBody FcstRunRequest request) {
        return CommonResult.success(calibrationRunService.runWithParams(request));
    }

    /** 简易自动率定 */
    @PostMapping("/autoTune")
    public CommonResult<Map<String, Object>> autoTune(@RequestBody FcstRunRequest request) {
        return CommonResult.success(calibrationRunService.autoTune(request));
    }
}
