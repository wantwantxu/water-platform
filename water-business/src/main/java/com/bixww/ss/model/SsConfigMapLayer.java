package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("图层配置")
@TableName("ss_config_map_layer")
public class SsConfigMapLayer {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("图层编码")
    private String layerCode;

    @ApiModelProperty("图层名称")
    private String layerName;

    @ApiModelProperty("图层类型")
    private String layerType;

    @ApiModelProperty("数据源类型")
    private String dataSourceType;

    @ApiModelProperty("请求地址")
    private String requestUrl;

    @ApiModelProperty("服务类型：geojson/wms/wmts/rest")
    private String serviceType;

    @ApiModelProperty("图标")
    private String icon;

    @ApiModelProperty("默认显示：1是0否")
    private Integer visible;

    @ApiModelProperty("刷新间隔(秒)")
    private Integer refreshInterval;

    @ApiModelProperty("样式")
    private String styleJson;

    @ApiModelProperty("扩展配置")
    private String configJson;

    @ApiModelProperty("所属系统ID")
    private String sysId;

    @ApiModelProperty("业务分组名（水雨情监测/水利对象等；空则按系统分组）")
    private String groupName;

    @ApiModelProperty("所属系统名称")
    @TableField(exist = false)
    private String sysName;
}
