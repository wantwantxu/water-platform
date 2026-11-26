package com.bixww.forecast.calibration.service;

import com.bixww.forecast.objects.dto.FcstRunRequest;

import java.util.Map;

public interface CalibrationRunService {
    /** 将率定参数写入方案参数表 */
    int applyParamsToPlan(FcstRunRequest request);

    /** 应用参数并运行对应模型，返回评分与保存条数 */
    Map<String, Object> runWithParams(FcstRunRequest request);

    /** 简易自动率定：在上下界内粗网格搜索后应用最优参数并运行 */
    Map<String, Object> autoTune(FcstRunRequest request);
}
