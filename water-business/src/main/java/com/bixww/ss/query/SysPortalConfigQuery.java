package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 门户参数配置查询条件。
 */
@Data
@ApiModel("门户参数配置")
public class SysPortalConfigQuery {

    @ApiModelProperty("主键")
    private BigDecimal id;

    @ApiModelProperty("归属系统编码")
    private String systemCode;

    @ApiModelProperty("参数键")
    private String configKey;

    @ApiModelProperty("参数值（JSON 字符串）")
    private String configValue;

    @ApiModelProperty("参数中文名")
    private String configName;

    @ApiModelProperty("分组")
    private String configGroup;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("描述")
    private String description;
}
