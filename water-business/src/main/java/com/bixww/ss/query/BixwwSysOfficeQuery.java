package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("单位管理")
public class BixwwSysOfficeQuery {

    @ApiModelProperty(value = "主键")
    private BigDecimal id;

    @ApiModelProperty(value = "单位名称")
    private String name;

}
