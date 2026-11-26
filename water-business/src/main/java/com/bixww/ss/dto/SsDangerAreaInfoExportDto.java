package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 功能描述: 水旱灾害-山洪联系人-导出文件Dto
 *
 * @Author: 王辉
 * @Date: 2024-05-09 19:40
 */
@Data
public class SsDangerAreaInfoExportDto {

    private String id;

    @ExcelProperty(value = "市(州)")
    private String city;

    @ExcelProperty(value = "县(市、区)")
    private String county;

    @ExcelProperty(value = "乡镇")
    private String township;

    @ExcelProperty(value = "村(组)")
    private String village;

    @ExcelProperty(value = "山洪沟名称")
    private String ditchName;

    @ExcelProperty(value = "危险区名称")
    private String dangerDistrictName;

    @ExcelProperty(value = "风险等级")
    private String riskLevel;

    @ExcelProperty(value = {"受威胁对象", "户数"})
    private String household;

    @ExcelProperty(value = {"受威胁对象", "人数"})
    private String people;

    @ExcelProperty(value = {"危险区经纬度","经度"})
    private String lgtd;

    @ExcelProperty(value = {"危险区经纬度", "纬度"})
    private String lttd;

    @ExcelProperty(value = {"雨量预警指标", "准备转移", "1小时"})
    private String preparation1;

    @ExcelProperty(value = {"雨量预警指标", "准备转移", "3小时"})
    private String preparation3;

    @ExcelProperty(value = {"雨量预警指标", "准备转移", "6小时"})
    private String preparation6;

    @ExcelProperty(value = {"雨量预警指标", "立即转移", "1小时"})
    private String immediately1;

    @ExcelProperty(value = {"雨量预警指标", "立即转移", "3小时"})
    private String immediately3;

    @ExcelProperty(value = {"雨量预警指标", "立即转移", "6小时"})
    private String immediately6;
}
