package com.bixww.ss.query;

import com.baomidou.mybatisplus.annotation.TableId;
import com.bixww.ss.model.SsHexinzhouislandInfo;

public class SsQuery {

    /**
     * 名称
     */
    private String name;

    /**
     * 编号
     */
    private String id;

    /**
     * 地址
     */
    private String address;

    /**
     * 经度
     */
    private double lgtd;

    /**
     * 维度
     */
    private double lttd;

    /**
     * 区域面积
     */
    private double area;

    /**
     * 人口
     */
    private long population;

    /**
     * 对外通道
     */
    private String roadtype;

    /**
     * 准备转移
     */
    private double prepareTransfer;

    /**
     * 立即转移
     */
    private double immediatelyTransfer;

    /**
     * 联系人
     */
    private String contactUser;

    /**
     * 联系电话
     */
    private String contactNumber;

    /**
     * 行政区代码
     */
    private String addvcd;

    /**
     * 行政区名称
     */
    private String addvnm;

    private String startDate;
    private String endDate;
    private String status;

    private String sendStatus;

    /**
     *  报警类型
     */
    private String msgType;

    /**
     *  通知范围
     */
    private String warnScope;

    /**
     *  通知方式
     */
    private String sendType;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(String sendStatus) {
        this.sendStatus = sendStatus;
    }

    public String getMsgType() {
        return msgType;
    }
    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getWarnScope() {
        return warnScope;
    }
    public void setWarnScope(String warnScope) {
        this.warnScope = warnScope;
    }

    public String getSendType() {
        return sendType;
    }
    public void setSendType(String sendType) {
        this.sendType = sendType;
    }
}
