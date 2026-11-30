package com.bixww.ss.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("图层配置")
public class SsConfigMapLayerQuery {

    @ApiModelProperty("主键")
    private BigDecimal id;

    @ApiModelProperty("图层编码")
    private String layerCode;

    @ApiModelProperty("图层名称")
    private String layerName;

    @ApiModelProperty("所属分组")
    private String groupName;

    @ApiModelProperty("图层类型")
    private String layerType;

    @ApiModelProperty("数据源类型")
    private String dataSourceType;

    @ApiModelProperty("请求地址")
    private String requestUrl;

    @ApiModelProperty("服务类型")
    private String serviceType;

    @ApiModelProperty("图标")
    private String icon;

    @ApiModelProperty("默认显示：1是0否")
    private Integer visible;

    @ApiModelProperty("刷新间隔")
    private Integer refreshInterval;

    @ApiModelProperty("样式")
    private String styleJson;

    @ApiModelProperty("扩展配置")
    private String configJson;

    @ApiModelProperty("所属系统ID")
    private String sysId;
}
