package com.bixww.forecast.stationstatus.dto;

/**
 * 电站数据存在状态返回对象。
 */
public class StationDataStatusDTO {
    /** 电站编码。 */
    private String stcd;
    /** 电站名称。 */
    private String stnm;
    /** 是否存在数据。 */
    private Boolean dataExists;
    /** 窗口内最新一条数据时间。 */
    private String latestDataTime;
    /** 最新流量。 */
    private Double latestFlow;
    /** 是否触发报警。 */
    private Boolean alarm;
    /** 报警信息。 */
    private String alarmMessage;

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

    public Boolean getDataExists() {
        return dataExists;
    }

    public void setDataExists(Boolean dataExists) {
        this.dataExists = dataExists;
    }

    public String getLatestDataTime() {
        return latestDataTime;
    }

    public void setLatestDataTime(String latestDataTime) {
        this.latestDataTime = latestDataTime;
    }

    public Double getLatestFlow() {
        return latestFlow;
    }

    public void setLatestFlow(Double latestFlow) {
        this.latestFlow = latestFlow;
    }

    public Boolean getAlarm() {
        return alarm;
    }

    public void setAlarm(Boolean alarm) {
        this.alarm = alarm;
    }

    public String getAlarmMessage() {
        return alarmMessage;
    }

    public void setAlarmMessage(String alarmMessage) {
        this.alarmMessage = alarmMessage;
    }
}