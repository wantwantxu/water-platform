package com.bixww.forecast.hydrod1D.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 一维水动力模型计算结果（计算参数 + 输出结果）
 */
@Data
@Schema(description = "一维水动力模型计算结果")
public class Hydrod1DCalcResultDTO {

    @Schema(description = "时刻")
    private LocalDateTime time;

    @Schema(description = "计算流量 (m³/s)")
    private Double forecastFlow;

    @Schema(description = "计算水位 (m)")
    private Double forecastLevel;

    @Schema(description = "降雨输入 (mm)")
    private Double rainfallInput;

    /* ---------- 可选: 计算中间参数 ---------- */

    @Schema(description = "计算波速 (m/s)")
    private Double waveSpeed;

    @Schema(description = "储蓄系数K (Muskingum)", example = "0.5")
    private Double storageCoefficient;

    @Schema(description = "加权系数X (Muskingum)", example = "0.2")
    private Double weightingFactor;
}
