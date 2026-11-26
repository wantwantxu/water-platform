package com.bixww.forecast.hydrod1D.service.impl;

import com.bixww.forecast.hydrod1D.dto.Hydrod1DParamDTO;
import com.bixww.forecast.hydrod1D.service.Hydrod1DService;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.sl.dto.StPptnRDto;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StPptnRService;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 一维水动力模型计算服务实现类
 */
@Service
public class Hydrod1DServiceImpl implements Hydrod1DService {
    @Autowired
    private StPptnRService rainfallService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;

    /**
     * 根据模型参数与降雨数据计算预报流量、水位
     *
     * @param paramDTO 一维水动力模型输入参数
     * @param startTime 模拟起始时间
     * @param endTime   模拟结束时间
     */
    @Override
    public void simulate(Hydrod1DParamDTO paramDTO,
                         String startTime,
                         String endTime) {
        String objectsId = paramDTO.getObjectsId();
        Integer planId = paramDTO.getPlanId();
        Integer modelId = paramDTO.getModelId();
        double L = paramDTO.getChannelLength();     // 河道长度(m)
        double S = paramDTO.getChannelSlope();      // 坡降
        double n = paramDTO.getChannelRoughness();  // 曼宁糙率
        double B = paramDTO.getSectionWidth();      // 宽度
        double dtMin = paramDTO.getTimeStep();      // 时间步长(min)
        double dt = dtMin * 60;                     // 秒
        // 初始流量（m³/s）
        double Q = paramDTO.getInitialFlow();
        // 初始水位（m）
        double H = paramDTO.getInitialWaterLevel();

        // 计算波速 (m/s)
        // 计算过水断面面积 A = B * H
        // B：河道宽度（m）
        // H：水深（m）
        // 表示矩形断面假设下的过水断面面积
        double A = B * H;
        // 计算水力半径 R = A / (湿周)
        // 湿周 = 2H + B（矩形断面）
        // R 表征水流阻力，与糙率公式有关
        double R = A / (2 * H + B);
        // 计算平均流速 V（m/s）
        // 曼宁公式：V = (1/n) * R^(2/3) * S^(1/2)
        // n：曼宁糙率系数（反映河道糙滑程度）
        // S：水面坡度（即能量坡度）
        // R：水力半径
        double V = (1.0 / n) * Math.pow(R, 2.0 / 3.0) * Math.sqrt(S);

        // 河道传播时间 (秒)
        double travelTime = L / V;
        long delaySteps = Math.round(travelTime / dt);

        // Muskingum 参数
        double K = travelTime / 3600;  // 储蓄系数 K（小时）
        double X = 0.3;                // 加权系数
        // 计算系数（基于 Muskingum-Cunge 一维水动力演算）
        double denom = 2 * K * (1 - X) + dt / 3600.0;
        // 计算 K1、K2、K3 系数（Muskingum 参数公式）
        // K ：滞后时间常数（单位：小时）
        // X ：权重系数（无量纲，介于 0~0.5）
        // dt：时间步长（秒）
        // 这些系数用于流量演算 Q(t) 的差分公式
        double K1 = (K * dt / 3600.0 - 2 * K * X) / denom;
        double K2 = (K * dt / 3600.0 + 2 * K * X) / denom;
        double K3 = (2 * K * (1 - X) - dt / 3600.0) / denom;

        // 降雨序列
        StationTimeSeriesQuery query = new StationTimeSeriesQuery();
        query.setStartDate(DateUtils.parseToLocalDateTime(startTime));
        query.setEndDate(DateUtils.parseToLocalDateTime(endTime));
        List<StPptnRDto> rainfallList = rainfallService.listRainRecords(query);
        List<SsFcstPlanResults> results = new ArrayList<>();

        double prevInflow = 0;
        for (int i = 0; i < rainfallList.size(); i++) {
            StPptnRDto rain = rainfallList.get(i);

            // 降雨转入流
            double inflow = rain.getDrp() * 0.5; // mm→m³/s 的简化经验换算

            // Muskingum 演算
            double outflow = K1 * inflow + K2 * prevInflow + K3 * Q;

            // 计算水位
            double newH = 0.8 * Math.pow(outflow, 0.4);

            // 输出时间：输入时间 + 传播延迟
            LocalDateTime forecastTime = DateUtils.toLocalDateTime(rain.getTm()).plusSeconds((long) travelTime);

            // 保存结果
            SsFcstPlanResults dto = new SsFcstPlanResults();
            dto.setTm(DateUtils.toDate(forecastTime));
            dto.setQ(outflow);
            dto.setZ(newH);
            dto.setObjectsId(objectsId);
            dto.setModelId(modelId);
            dto.setPlanId(planId);
            results.add(dto);

            // 更新状态
            prevInflow = inflow;
            Q = outflow;
            H = newH;
        }

        // 批量保存
        ssFcstPlanResultsService.save(results);
    }

}
