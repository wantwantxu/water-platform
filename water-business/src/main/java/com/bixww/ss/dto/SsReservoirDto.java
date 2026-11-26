package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel(value = "水库扩展信息")
@Data
public class SsReservoirDto {

    @ExcelProperty(value = "测站编码")
    private String stcd;

    @ExcelProperty(value = "测站名称")
    private String stnm;

    @ExcelProperty(value = "径流系数")
    private Double runoffCoefficient;

    @ExcelProperty(value = "备注")
    private String remark;

}
