package com.bixww.duty.query;

import com.bixww.xcommon.vo.QueryParam;

import java.util.Date;

public class ExternalTransferConfigQuery extends QueryParam {
    private Integer enable;
    private Integer sendFrequency;
    private Date startTime;
    private Date endTime;

    public Integer getEnable() {
        return enable;
    }

    public void setEnable(Integer enable) {
        this.enable = enable;
    }

    public Integer getSendFrequency() {
        return sendFrequency;
    }

    public void setSendFrequency(Integer sendFrequency) {
        this.sendFrequency = sendFrequency;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }
}
