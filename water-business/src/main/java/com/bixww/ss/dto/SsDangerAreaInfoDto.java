package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;

public class SsDangerAreaInfoDto  {

    @ExcelProperty(value = "ID")
    private String id;
    @ExcelProperty(value = "名称")
    private String name;
    @ExcelProperty(value = "行政区划代码")
    private String addvcd;
    @ExcelProperty(value = "行政区划名称")
    private String addvnm;
    @ExcelProperty(value = "经度")
    private Double lgtd;
    @ExcelProperty(value = "纬度")
    private Double lttd;
    @ExcelProperty(value = "准备转移")
    private String prepareTransfer;
    @ExcelProperty(value = "立即转移")
    private String immediatelyTransfer;

    @ExcelProperty(value = "关联测站")
    private String stcd;

    @ExcelProperty(value = "汇流时长")
    private String convergeIntv;

    public SsDangerAreaInfoDto() {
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

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public String getAddvnm() {
        return addvnm;
    }

    public void setAddvnm(String addvnm) {
        this.addvnm = addvnm;
    }

    public Double getLgtd() {
        return lgtd;
    }

    public void setLgtd(Double lgtd) {
        this.lgtd = lgtd;
    }

    public Double getLttd() {
        return lttd;
    }

    public void setLttd(Double lttd) {
        this.lttd = lttd;
    }

    public String getPrepareTransfer() {
        return prepareTransfer;
    }

    public void setPrepareTransfer(String prepareTransfer) {
        this.prepareTransfer = prepareTransfer;
    }

    public String getImmediatelyTransfer() {
        return immediatelyTransfer;
    }

    public void setImmediatelyTransfer(String immediatelyTransfer) {
        this.immediatelyTransfer = immediatelyTransfer;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getConvergeIntv() {
        return convergeIntv;
    }

    public void setConvergeIntv(String convergeIntv) {
        this.convergeIntv = convergeIntv;
    }
}
