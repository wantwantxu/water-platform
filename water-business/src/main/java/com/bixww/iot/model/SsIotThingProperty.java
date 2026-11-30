package com.bixww.iot.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物模型-属性；(ss_iot_thing_property)表实体。
 * <p>
 * 值来源(value_source)：device_upload 设备上传 / calc 计算生成 / system 系统生成 / manual 人工录入。
 * 当 value_source=calc 时，calc_method 指定计算方式，calc_config 存对应的配置 JSON。
 * data_type 为 struct/array 时，specs 存嵌套结构 JSON（无限层）。
 * </p>
 */
@Data
@ApiModel("物模型-属性")
@TableName("ss_iot_thing_property")
public class SsIotThingProperty {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("物模型 ID")
    private BigDecimal modelId;

    @ApiModelProperty("属性标识符")
    private String identifier;

    @ApiModelProperty("属性名称")
    private String name;

    @ApiModelProperty("数据类型 double/int/string/bool/enum/struct/array")
    private String dataType;

    @ApiModelProperty("嵌套结构 JSON（struct/array 时）")
    private String specs;

    @ApiModelProperty("读写模式 rw/r")
    private String accessMode;

    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty("值来源 device_upload/calc/system/manual")
    private String valueSource;

    @ApiModelProperty("计算方式 java_bean/expression/sql/python/script")
    private String calcMethod;

    @ApiModelProperty("计算配置 JSON（按 calc_method）")
    private String calcConfig;

    @ApiModelProperty("排序")
    private Integer sort;
}
