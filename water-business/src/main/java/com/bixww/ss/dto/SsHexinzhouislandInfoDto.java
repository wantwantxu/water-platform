package com.bixww.ss.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SsHexinzhouislandInfoDto {

    /**
     * 编号
     */
    @ExcelProperty(value = "编号")
    private String id;
    /**
     * 名称
     */
    @ExcelProperty(value = "洲岛名称")
    private String name;

    /**
     * 地址
     */
    @ExcelProperty(value = "地址")
    private String address;

    /**
     * 经度
     */
    @ExcelProperty(value = "经度")
    private double lgtd;

    /**
     * 维度
     */
    @ExcelProperty(value = "纬度")
    private double lttd;

    /**
     * 区域面积
     */
    @ExcelProperty(value = "区域面积")
    private double area;

    /**
     * 人口
     */
    @ExcelProperty(value = "人口")
    private long population;

    /**
     * 对外通道
     */
    @ExcelProperty(value = "对外通道")
    private String roadtype;

    /**
     * 准备转移
     */
    @ExcelProperty(value = "准备转移")
    private double prepareTransfer;

    /**
     * 立即转移
     */
    @ExcelProperty(value = "立即转移")
    private double immediatelyTransfer;

    /**
     * 联系人
     */
    @ExcelProperty(value = "联系人")
    private String contactUser;

    /**
     * 联系电话
     */
    @ExcelProperty(value = "联系电话")
    private String contactNumber;

    /**
     * 行政区代码
     */
    @ExcelProperty(value = "行政区代码")
    private String addvcd;

    /**
     * 行政区名称
     */
    @ExcelProperty(value = "行政区名称")
    private String addvnm;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLgtd() {
        return lgtd;
    }

    public void setLgtd(double lgtd) {
        this.lgtd = lgtd;
    }

    public double getLttd() {
        return lttd;
    }

    public void setLttd(double lttd) {
        this.lttd = lttd;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public long getPopulation() {
        return population;
    }

    public void setPopulation(long population) {
        this.population = population;
    }

    public String getRoadtype() {
        return roadtype;
    }

    public void setRoadtype(String roadtype) {
        this.roadtype = roadtype;
    }

    public double getPrepareTransfer() {
        return prepareTransfer;
    }

    public void setPrepareTransfer(double prepareTransfer) {
        this.prepareTransfer = prepareTransfer;
    }

    public double getImmediatelyTransfer() {
        return immediatelyTransfer;
    }

    public void setImmediatelyTransfer(double immediatelyTransfer) {
        this.immediatelyTransfer = immediatelyTransfer;
    }

    public String getContactUser() {
        return contactUser;
    }

    public void setContactUser(String contactUser) {
        this.contactUser = contactUser;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
