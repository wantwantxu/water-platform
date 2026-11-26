package com.bixww.ss.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("流域面雨量计算结果")
public class SsBasinAreaRainfallDto {

    @ApiModelProperty("流域ID")
    private String basinId;

    @ApiModelProperty("流域编码")
    private String basinCode;

    @ApiModelProperty("流域名称")
    private String basinName;

    @ApiModelProperty("统计时长，单位小时")
    private Integer durationHour;

    @ApiModelProperty("面雨量")
    private BigDecimal areaRainfall;
}
