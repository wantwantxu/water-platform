package com.bixww.ss.dto;
import com.alibaba.excel.annotation.ExcelProperty;

public class SsStationKDto {
    @ExcelProperty(value = "ID")
    private String id;
    /**
     * 测站编码
     */
    @ExcelProperty(value = "站码")
    private String stcd;
    /**
     * 测站名称
     */
    @ExcelProperty(value = "站名")
    private String stnm;
    /**
     * k值
     */
    @ExcelProperty(value = "k值")
    private String kprice;

    /**
     * 最大值
     */
    @ExcelProperty(value = "最大值")
    private String maxValue;

    /**
     * 月份
     */
    @ExcelProperty(value = "月份")
    private String tm;
}
