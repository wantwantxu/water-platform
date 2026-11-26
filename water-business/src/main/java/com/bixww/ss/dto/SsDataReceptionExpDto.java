package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;

import java.util.Date;

public class SsDataReceptionExpDto {

    @ExcelProperty(value = "ID")
    private String id;
    @ExcelProperty(value = "测站ID")
    private String stcd;
    @ExcelProperty(value = "测站名称")
    private String stnm;
    @ExcelProperty(value = "类型")
    private String type;
    @ExcelProperty(value = "时间")
    private Date tm;
    @ExcelProperty(value = "备注")
    private String comments;

    public SsDataReceptionExpDto() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
