package com.bixww.forecast.waterSurfaceLine.dto;
import lombok.Data;
import java.util.List;
@Data
public class ForecastRequest {
    private String objectsId;
    private double initialUpstreamWaterLevel; // t0 时刻上游水位
    private Double fixedUpstreamWaterLevel;   // 可选：若存在固定控制水位则填入
    private List<DischargePoint> dischargeSeries; // 按时间升序
}