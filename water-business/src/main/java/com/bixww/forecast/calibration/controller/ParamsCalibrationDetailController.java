package com.bixww.forecast.calibration.controller;

import com.bixww.forecast.calibration.model.SsFcstParamsCalibrationDetail;
import com.bixww.forecast.calibration.service.SsFcstParamsCalibrationDetailService;
import com.bixww.common.vo.CommonResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/forecast/paramsCalibrationDetail")
@RequiredArgsConstructor
public class ParamsCalibrationDetailController {

    private final SsFcstParamsCalibrationDetailService ssFcstParamsCalibrationDetailService;

    /** 查询所有 */
    @GetMapping("/list")
    @ResponseBody
    public CommonResult<List<SsFcstParamsCalibrationDetail>> list(@RequestParam Integer calibrationId) {
        return CommonResult.success(ssFcstParamsCalibrationDetailService.list(calibrationId));
    }
}
