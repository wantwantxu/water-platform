package com.bixww.sl.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * 降水视图对象 ST_PPTN_R
 *
 * @author ruoyi
 * @date 2022-04-10
 */
@Data
@ApiModel("降水视图对象")
@ExcelIgnoreUnannotated
public class StPptnRVo {

    private static final long serialVersionUID = 1L;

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
     * 时段降水量(mm)
     */
    @ExcelProperty(value = "时段降水量(mm)")
    @ApiModelProperty("时段降水量(mm)")
    private Double drp;

    /**
     * 时段长(h)
     */
    @ExcelProperty(value = "时段长(h)")
    @ApiModelProperty("时段长(h)")
    private Double intv;

    /**
     * 降水历时
     */
    @ExcelProperty(value = "降水历时")
    @ApiModelProperty("降水历时")
    private Double pdr;

    /**
     * 日降水量(mm)
     */
    @ExcelProperty(value = "日降水量(mm)")
    @ApiModelProperty("日降水量(mm)")
    private Double dyp;

    /**
     * 天气状况
     */
    @ExcelProperty(value = "天气状况")
    @ApiModelProperty("天气状况")
    private String wth;


}
