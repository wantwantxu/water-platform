package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "水库扩展信息")
@Data
@TableName("ss_reservoir")
public class SsReservoir {

  @TableId
  @ApiModelProperty(value = "测站编码")
  private String stcd;

  @ApiModelProperty(value = "测站名称")
  private String stnm;

  @ApiModelProperty(value = "径流系数")
  private Double runoffCoefficient;

  @ApiModelProperty(value = "备注")
  private String remark;

}
