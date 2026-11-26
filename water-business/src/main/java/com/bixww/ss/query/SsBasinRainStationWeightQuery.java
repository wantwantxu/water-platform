package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("流域实测雨量站权重查询参数")
public class SsBasinRainStationWeightQuery {

    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty("流域ID")
    private String basinId;

    @ApiModelProperty("测站编码")
    private String stcd;

    @ApiModelProperty("权重值")
    private BigDecimal weightValue;

    @ApiModelProperty("泰森多边形面积")
    private BigDecimal polygonArea;

    @ApiModelProperty("权重类型")
    private String weightType;

    @ApiModelProperty("备注")
    private String remark;
}
