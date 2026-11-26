package com.bixww.sl.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel("1小时降雨对象")
public class RainHourVo {

    /**
     * 测站编码
     */
    @ExcelProperty(value = "测站编码")
    @ApiModelProperty("测站编码")
    private String stcd;

    /**
     * 时间
     */
    @ExcelProperty(value = "时间")
    @ApiModelProperty("时间")
    private Date tm;

    /**
     * 雨量值
     */
    @ExcelProperty(value = "雨量值")
    @ApiModelProperty("雨量值")
    private BigDecimal val;

//    /**
//     * 等级
//     */
//    @ExcelProperty(value = "等级")
//    @ApiModelProperty("等级")
//    private int grade;

}
