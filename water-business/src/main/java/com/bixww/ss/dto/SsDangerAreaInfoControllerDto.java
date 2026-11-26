package com.bixww.ss.dto;
import com.alibaba.excel.annotation.ExcelProperty;

public class SsDangerAreaInfoControllerDto {

    @ExcelProperty(index = 0)
    private String id;
    @ExcelProperty(index = 1)
    private String name;
    @ExcelProperty(index = 2)
    private String addvcd;
    @ExcelProperty(index = 3)
    private String addvnm;
    @ExcelProperty(index = 4)
    private String lgtd;
    @ExcelProperty(index = 5)
    private String lttd;
    @ExcelProperty(index = 6)
    private String prepareTransfer;
    @ExcelProperty(index = 7)
    private String immediatelyTransfer;
    @ExcelProperty(index = 8)
    private String stcd;
    @ExcelProperty(index = 9)
    private String convergeIntv;


    public SsDangerAreaInfoControllerDto() {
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

    public String getLgtd() {
        return lgtd;
    }

    public void setLgtd(String lgtd) {
        this.lgtd = lgtd;
    }

    public String getLttd() {
        return lttd;
    }

    public void setLttd(String lttd) {
        this.lttd = lttd;
    }

    public String getAddvnm() {
        return addvnm;
    }

    public void setAddvnm(String addvnm) {
        this.addvnm = addvnm;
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
