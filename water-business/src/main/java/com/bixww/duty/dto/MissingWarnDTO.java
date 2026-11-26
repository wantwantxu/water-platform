package com.bixww.duty.dto;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class MissingWarnDTO {
    private String stcd;
    private String alertType; // PERIODIC_MISSING/CONTINUOUS_MISSING/MISSING_HEARTBEAT
    private Timestamp lastReportTime;
    private String message;
    private LocalDateTime createTime = LocalDateTime.now();

    public MissingWarnDTO(String stcd, String alertType, Timestamp lastReportTime, String message) {
        this.stcd = stcd;
        this.alertType = alertType;
        this.lastReportTime = lastReportTime;
        this.message = message;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public Timestamp getLastReportTime() {
        return lastReportTime;
    }

    public void setLastReportTime(Timestamp lastReportTime) {
        this.lastReportTime = lastReportTime;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}