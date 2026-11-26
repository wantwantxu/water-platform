package com.bixww.forecast.pa.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "方案结果查询参数")
public class SsPaPlanResultQuery {

    @Schema(description = "方案ID")
    private Integer planId;

    @Schema(description = "对象ID（测站ID/河段ID等）")
    private String objectsId;

    @Schema(description = "开始时间")
    private LocalDate startTime;

    @Schema(description = "结束时间")
    private LocalDate endTime;

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNo = 1;

    @Schema(description = "每页大小", defaultValue = "20")
    private Integer pageSize = 20;
}
