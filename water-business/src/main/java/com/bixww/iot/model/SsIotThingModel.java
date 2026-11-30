package com.bixww.iot.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 物模型（设备产品物模型定义）；(ss_iot_thing_model)表实体。
 * <p>
 * 定义一类设备的产品物模型，下挂属性 / 事件 / 服务三种子配置。
 * </p>
 */
@Data
@ApiModel("物模型")
@TableName("ss_iot_thing_model")
public class SsIotThingModel {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("模型编码（业务唯一）")
    private String modelCode;

    @ApiModelProperty("模型名称")
    private String modelName;

    @ApiModelProperty("产品标识（TSL profile.productKey）")
    private String productKey;

    @ApiModelProperty("设备分类")
    private String category;

    @ApiModelProperty("版本号")
    private String version;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;

    @ApiModelProperty("创建人")
    private String createBy;

    @ApiModelProperty("更新人")
    private String updateBy;
}
