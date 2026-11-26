package com.bixww.forecast.waterSurfaceLine.service;

import com.bixww.forecast.api.dto.ForecastRequest;
import com.bixww.forecast.waterSurfaceLine.dto.DischargePoint;
import com.bixww.forecast.waterSurfaceLine.dto.ForecastStepResult;
import com.bixww.forecast.waterSurfaceLine.model.WaterSurfaceLine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 准稳态水面线预报服务（Quasi-steady）
 * 思路：对每个 time step（比如每小时）：
 *   - 取该时刻的流量 Q(t)
 *   - 以上一个时刻的上游水位作为本时刻上游边界（或使用固定上游水位）
 *   - 调用 WaterSurfaceServiceV2.computeFromUpstream(objectsId, Q, H_up)
 *   - 记录并返回整条河段各断面水位
 */
@Service
public class WaterSurfaceForecastService {

    @Autowired
    private WaterSurfaceService steadySolver; // 你之前的从上往下实现

    /**
     * 产生预报序列
     *
     * @param req - 请求包含 objectsId, 初始上游水位/可选固定上游, 以及流量时间序列（按时间升序）
     * @return 每个时刻的断面水位列表（按断面顺序）
     */
    public List<ForecastStepResult> forecast(ForecastRequest req) {
        List<ForecastStepResult> out = new ArrayList<>();
        if (req == null || req.getDischargeSeries() == null || req.getDischargeSeries().isEmpty()) {
            throw new IllegalArgumentException("缺少流量序列");
        }

        // 初始上游水位（作为第一个时刻的上游边界）
        double currentUpstreamWaterLevel = req.getInitialUpstreamWaterLevel();

        // 若用户提供了固定上游边界（例如水库控制水位），优先使用该固定值
        boolean useFixedUpstream = req.getFixedUpstreamWaterLevel() != null;

        for (DischargePoint dp : req.getDischargeSeries()) {
            double Q = dp.getQ();

            double upstreamForThisStep = useFixedUpstream ? req.getFixedUpstreamWaterLevel() : currentUpstreamWaterLevel;

            // 调用 steady solver：已知上游水位与本时刻流量，求整条河段水位分布
            List<WaterSurfaceLine> ws = steadySolver.computeFromUpstream(req.getObjectsId(), Q, upstreamForThisStep);

            // 组装输出这一时刻的结构
            ForecastStepResult step = new ForecastStepResult();
            step.setTime(dp.getTime());
            step.setQ(Q);
            step.setWaterSurface(ws);

            out.add(step);

            // 为下一时刻准备上游水位边界：可以选用当前上游断面计算出的水位（更自然）
            // 假设 ws 的第一个元素为上游断面
            if (!ws.isEmpty()) {
                currentUpstreamWaterLevel = ws.get(0).getWaterLevel();
            }
        }

        return out;
    }
}
