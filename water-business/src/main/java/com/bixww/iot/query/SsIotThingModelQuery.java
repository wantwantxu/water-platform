package com.bixww.iot.query;

import com.bixww.xcommon.vo.QueryParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 物模型查询条件（继承 QueryParam 获得分页能力）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("物模型查询条件")
public class SsIotThingModelQuery extends QueryParam {

    @ApiModelProperty("主键")
    private BigDecimal id;

    @ApiModelProperty("模型编码（模糊）")
    private String modelCode;

    @ApiModelProperty("模型名称（模糊）")
    private String modelName;

    @ApiModelProperty("产品标识（模糊）")
    private String productKey;

    @ApiModelProperty("设备分类")
    private String category;
}
