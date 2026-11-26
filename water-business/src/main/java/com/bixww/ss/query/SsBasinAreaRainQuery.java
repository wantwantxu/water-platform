package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel("面雨量计算参数")
public class SsBasinAreaRainQuery {

    @ApiModelProperty("流域ID")
    private String basinId;

    @ApiModelProperty("时长列表，单位小时，例如 [3,6,12]")
    private List<Integer> durationHours;

    @ApiModelProperty("统计截止时间，空则取当前时间")
    private LocalDateTime endTime;
}
