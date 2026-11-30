package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 门户参数配置；(sys_portal_config)表实体
 * <p>
 * 通用的系统级参数存储，按 system_code 区分归属前端应用（如 hydrolink），
 * 按 config_group 分组（如 rainWarn 雨量预警阈值、map 地图参数），
 * config_value 存 JSON 字符串以兼容结构化参数。
 * </p>
 */
@Data
@ApiModel("门户参数配置")
@TableName("sys_portal_config")
public class SysPortalConfig {

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty("归属系统编码（hydrolink / waterhub 等）")
    private String systemCode;

    @ApiModelProperty("参数键（如 rainWarn_1h / map_center）")
    private String configKey;

    @ApiModelProperty("参数值（JSON 字符串）")
    private String configValue;

    @ApiModelProperty("参数中文名（界面展示）")
    private String configName;

    @ApiModelProperty("分组（rainWarn / map 等，界面分组展示）")
    private String configGroup;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("描述")
    private String description;
}
