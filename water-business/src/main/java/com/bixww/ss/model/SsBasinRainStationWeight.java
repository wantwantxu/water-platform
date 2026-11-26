package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("流域实测雨量站权重表")
@TableName("ss_basin_rain_station_weight")
public class SsBasinRainStationWeight {

    @ApiModelProperty("主键")
    @TableId(type = IdType.INPUT)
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

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
