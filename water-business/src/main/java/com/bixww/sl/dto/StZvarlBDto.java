package com.bixww.sl.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class StZvarlBDto {
    @ExcelProperty(value = "测站编码")
    private String stcd;

    @ExcelProperty(value = "施测时间")
    private Date mstm;

    @ExcelProperty(value = "点序号")
    private BigDecimal ptno;

    @ExcelProperty(value = "库水位")
    private BigDecimal rz;

    @ExcelProperty(value = "蓄水量")
    private BigDecimal w;

    @ExcelProperty(value = "水面面积")
    private BigDecimal wsfa;

    @ExcelProperty(value = "时间戳")
    private Date moditime;

}
