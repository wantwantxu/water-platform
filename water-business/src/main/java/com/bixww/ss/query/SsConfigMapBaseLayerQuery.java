package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("底图配置")
public class SsConfigMapBaseLayerQuery {

    @ApiModelProperty("主键")
    private BigDecimal id;

    @ApiModelProperty("底图名称")
    private String name;

    @ApiModelProperty("底图类型")
    private String type;

    @ApiModelProperty("服务地址")
    private String url;

    @ApiModelProperty("token")
    private String token;

    @ApiModelProperty("最小级别")
    private Integer minZoom;

    @ApiModelProperty("最大级别")
    private Integer maxZoom;

    @ApiModelProperty("默认显示：1是0否")
    private Integer visible;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("扩展配置")
    private String configJson;

    @ApiModelProperty("所属系统ID")
    private String sysId;
}
