package com.bixww.notify.sendLog.vo;

import com.bixww.xcommon.vo.QueryParam;

import java.util.List;

public class NotifySendLogQuery extends QueryParam {

    private String notifyMethod;

    private String sendStatus;
    private String receiveStatus;
    private String sendTime;

    private String targetType;

    private String startDate;
    private String endDate;

    private List<String> warnTypeList;

    /** 业务ID（报警日志ID），用于精确查询某一条报警记录对应的通知发送记录 */
    private String businessId;

    public String getNotifyMethod() {
        return notifyMethod;
    }

    public void setNotifyMethod(String notifyMethod) {
        this.notifyMethod = notifyMethod;
    }

    public String getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(String sendStatus) {
        this.sendStatus = sendStatus;
    }

    public String getReceiveStatus() {
        return receiveStatus;
    }

    public void setReceiveStatus(String receiveStatus) {
        this.receiveStatus = receiveStatus;
    }

    public String getSendTime() {
        return sendTime;
    }

    public void setSendTime(String sendTime) {
        this.sendTime = sendTime;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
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

    public List<String> getWarnTypeList() {
        return warnTypeList;
    }

    public void setWarnTypeList(List<String> warnTypeList) {
        this.warnTypeList = warnTypeList;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }
}
