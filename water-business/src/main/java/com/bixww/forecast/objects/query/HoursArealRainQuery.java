package com.bixww.forecast.objects.query;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "小时面雨量查询条件")
public class HoursArealRainQuery {
    @Schema(description ="方案ID", name = "方案ID")
    private Integer planId;

    @Schema(description ="模型ID", name = "模型ID")
    private Integer modelId;        // 模型ID

    @Schema(description ="开始时间", name = "开始时间")
    private LocalDateTime startTime; // 开始时间

    @Schema(description ="结束时间", name = "结束时间")
    private LocalDateTime endTime;   // 结束时间

    @Schema(description ="聚合步长", name = "聚合步长")
    private Integer intervalHours;   // 聚合步长（小时），如 1/3/6/12/24
}
