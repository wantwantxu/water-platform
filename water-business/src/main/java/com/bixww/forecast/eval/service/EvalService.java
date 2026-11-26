package com.bixww.forecast.eval.service;


import com.bixww.forecast.eval.dto.EvaluationResult;
import com.bixww.forecast.eval.dto.FlowData;

import java.util.List;

/**
 * 评价实现类（示例实现）
 * - 支持通过上传文件（CSV）或从 DB 获取序列
 * - 计算每站点的评价指标并保存 run / timeseries / site_result
 */
public interface EvalService {

    EvaluationResult evaluateForecast(String objectsId);

    EvaluationResult evaluateForecast(List<FlowData> observed, List<FlowData> forecast);
}
