package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;

public class SsSparePartsInfoDto {

    @ExcelProperty(value = "ID")
    private String id;
    @ExcelProperty(value = "名称")
    private String name;
    @ExcelProperty(value = "类型")
    private String type;
    @ExcelProperty(value = "数量")
    private double num;
    @ExcelProperty(value = "单位")
    private String unit;
    @ExcelProperty(value = "状态")
    private String status;
    @ExcelProperty(value = "备注")
    private String comments;

    public SsSparePartsInfoDto() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getNum() {
        return num;
    }

    public void setNum(double num) {
        this.num = num;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

}
