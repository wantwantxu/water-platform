package com.bixww.forecast.objects.query;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "面雨量查询条件")
public class ArealRainQuery {
    @Schema(description ="方案ID", name = "方案ID")
    private Integer planId;         // 方案ID

    @Schema(description ="模型ID", name = "模型ID")
    private Integer modelId;        // 模型ID

    @Schema(description ="开始时间", name = "开始时间")
    private LocalDateTime startTime; // 开始时间

    @Schema(description ="结束时间", name = "结束时间")
    private LocalDateTime endTime;   // 结束时间

    @Schema(description ="时间粒度", name = "时间粒度")
    private String intervalType;    // 时间粒度: hour / day
}
