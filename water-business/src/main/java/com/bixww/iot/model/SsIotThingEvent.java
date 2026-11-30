package com.bixww.iot.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物模型-事件；(ss_iot_thing_event)表实体。
 * <p>
 * 设备运行中主动上报的告警、故障或通知，output_data 存输出参数 JSON 数组。
 * </p>
 */
@Data
@ApiModel("物模型-事件")
@TableName("ss_iot_thing_event")
public class SsIotThingEvent {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("物模型 ID")
    private BigDecimal modelId;

    @ApiModelProperty("事件标识符")
    private String identifier;

    @ApiModelProperty("事件名称")
    private String name;

    @ApiModelProperty("事件类型 info/alert/error")
    private String eventType;

    @ApiModelProperty("输出参数 JSON 数组")
    private String outputData;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("排序")
    private Integer sort;
}
