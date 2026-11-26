package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("单位管理")
@TableName("bixww_sys_office")
public class BixwwSysOffice {

    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private BigDecimal id;

    @ApiModelProperty(value = "单位名称")
    private String name;

}
