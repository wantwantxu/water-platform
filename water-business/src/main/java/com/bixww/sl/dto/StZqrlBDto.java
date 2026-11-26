package com.bixww.sl.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class StZqrlBDto {
    @ExcelProperty(value = "测站编码")
    private String stcd;

    @ExcelProperty(value = "曲线名称")
    private String lnnm;

    @ExcelProperty(value = "启用时间")
    private Date bgtm;

    @ExcelProperty(value = "点序号")
    private String ptno;

    @ExcelProperty(value = "水位")
    private String z;

    @ExcelProperty(value = "流量")
    private String q;

    @ExcelProperty(value = "备注")
    private String comments;

    @ExcelProperty(value = "时间戳")
    private Date moditime;
}
