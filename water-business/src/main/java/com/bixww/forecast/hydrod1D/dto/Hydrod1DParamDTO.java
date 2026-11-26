package com.bixww.forecast.hydrod1D.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 一维水动力模型参数传输对象
 * <p>
 * 包含：河道几何参数、边界条件、控制参数等
 * 由用户在前端配置后一次性提交保存。
 */
@Data
@Schema(description = "一维水动力模型输入参数")
public class Hydrod1DParamDTO {

    @Schema(description = "方案ID", example = "12")
    private Integer planId;

    @Schema(description = "预报对象ID", example = "607KJ091")
    private String objectsId;

    @Schema(description = "模型ID", example = "101")
    private Integer modelId;

    /* ------------------- 河道几何参数 ------------------- */

    @Schema(description = "河道长度 (m)", example = "15000")
    private Double channelLength;

    @Schema(description = "河道坡降 (‰ 或 m/m)", example = "0.002")
    private Double channelSlope;

    @Schema(description = "曼宁糙率 n (无量纲)", example = "0.035")
    private Double channelRoughness;

    @Schema(description = "平均断面宽度 (m)", example = "20")
    private Double sectionWidth;

    /* ------------------- 边界与初始条件 ------------------- */

    @Schema(description = "上游测站编码", example = "60101200")
    private String upstreamStcd;

    @Schema(description = "下游测站编码", example = "60101500")
    private String downstreamStcd;

    @Schema(description = "初始水位 (m)", example = "320.5")
    private Double initialWaterLevel;

    @Schema(description = "初始流量 (m³/s)", example = "50.0")
    private Double initialFlow;

    /* ------------------- 模型控制参数 ------------------- */

    @Schema(description = "时间步长 (分钟)", example = "10")
    private Double timeStep;

    @Schema(description = "模拟时长 (小时)", example = "24")
    private Double simDuration;
}
