package com.bixww.notify.notifyRule.query;

import java.util.Date;

public class DutyScheduleQuery {

    private Date scheduleDate;
    private Integer personnelId;
    private String dutyRole;
    private String personnelName;
    private Integer isManuallyAdjusted;
    private Date startDate;
    private Date endDate;

    public Date getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(Date scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public Integer getPersonnelId() {
        return personnelId;
    }

    public void setPersonnelId(Integer personnelId) {
        this.personnelId = personnelId;
    }

    public String getDutyRole() {
        return dutyRole;
    }

    public void setDutyRole(String dutyRole) {
        this.dutyRole = dutyRole;
    }

    public String getPersonnelName() {
        return personnelName;
    }

    public void setPersonnelName(String personnelName) {
        this.personnelName = personnelName;
    }

    public Integer getIsManuallyAdjusted() {
        return isManuallyAdjusted;
    }

    public void setIsManuallyAdjusted(Integer isManuallyAdjusted) {
        this.isManuallyAdjusted = isManuallyAdjusted;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
}
