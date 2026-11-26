package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("流域表")
@TableName("ss_basin")
public class SsBasin {

    @ApiModelProperty("主键")
    @TableId(type = IdType.INPUT)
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

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
