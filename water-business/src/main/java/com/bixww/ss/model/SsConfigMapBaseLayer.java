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
@ApiModel("底图配置")
@TableName("ss_config_map_base_layer")
public class SsConfigMapBaseLayer {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("底图名称")
    private String name;

    @ApiModelProperty("底图类型：xyz/wmts/wms/vector")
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

    @ApiModelProperty("所属系统名称")
    @TableField(exist = false)
    private String sysName;
}
