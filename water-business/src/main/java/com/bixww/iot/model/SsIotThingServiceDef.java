package com.bixww.iot.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物模型-服务；(ss_iot_thing_service_def)表实体。
 * <p>
 * 云端向设备下发的复杂执行指令（如开门、校准），input_data/output_data 分别存入参/出参 JSON 数组。
 * 表名与类名加 Def 后缀，避免与 Spring Service 层命名冲突。
 * </p>
 */
@Data
@ApiModel("物模型-服务")
@TableName("ss_iot_thing_service_def")
public class SsIotThingServiceDef {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("物模型 ID")
    private BigDecimal modelId;

    @ApiModelProperty("服务标识符")
    private String identifier;

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("调用方式 async/sync")
    private String callType;

    @ApiModelProperty("输入参数 JSON 数组")
    private String inputData;

    @ApiModelProperty("输出参数 JSON 数组")
    private String outputData;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("排序")
    private Integer sort;
}
