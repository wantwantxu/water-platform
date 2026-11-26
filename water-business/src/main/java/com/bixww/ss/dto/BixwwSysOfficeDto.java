package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("单位管理")
public class BixwwSysOfficeDto {

    @ExcelProperty(value = "主键")
    private BigDecimal id;

    @ExcelProperty(value = "单位名称")
    private String name;

}
