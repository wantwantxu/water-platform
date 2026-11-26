package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("流域查询参数")
public class SsBasinQuery {

    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty("流域编码")
    private String basinCode;

    @ApiModelProperty("流域名称")
    private String basinName;

    @ApiModelProperty("上级流域")
    private String parentId;

    @ApiModelProperty("流域级别")
    private Integer basinLevel;

    @ApiModelProperty("行政区划")
    private String areaCode;

    @ApiModelProperty("流域面积")
    private BigDecimal basinArea;

    @ApiModelProperty("河流名称")
    private String riverName;

    @ApiModelProperty("备注")
    private String remark;
}
