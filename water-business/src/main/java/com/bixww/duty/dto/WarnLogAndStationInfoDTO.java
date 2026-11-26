package com.bixww.duty.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class WarnLogAndStationInfoDTO {
    private Long id;
    private String stcd;  // 测站编码
    private String stnm;  // 测站名称
    private Timestamp tm;  // 监测时间
    private BigDecimal rtValue;  // 实测值
    private BigDecimal triggerValue;  // 实际触发值
    private BigDecimal thresholdValue;  // 报警阈值
    private String unit;  // 单位，mm、m 等
    private Integer warnLevel;  // 报警等级，1=红, 2=橙, 3=黄, 4=蓝
    private String warnType;  // 报警类型，如 rain, water_level, device_offline 等
    private Timestamp triggerTime;  // 报警触发时间
    private String sendStatus;  // 通知发送状态，0=未发, 1=已发, 2=失败
    private Timestamp resolveTime;  // 报警解除时间
    private String handleStatus;  // 处置状态
    private String sendTargetType;  // 发送目标类型
    private String warnContent;  // 报警内容（按 notify-message.yml oa 模板渲染）
    /** 通知失败原因 */
    private String notifyFailReason;

    /**
     * 测站所属河流的中文名称。
     */
    private String rvnm;

    /**
     * 测站所属水系的中文名称。
     */
    private String hnnm;

    /**
     * 测站所属流域的中文名称。
     */
    private String bsnm;

    /**
     * 测站代表点所在地理位置的东经度，单位为度，保留6位小数。
     */
    private BigDecimal lgtd;

    /**
     * 测站代表点所在地理位置的北纬度，单位为度，保留6位小数。
     */
    private BigDecimal lttd;

    /**
     * 测站代表点所在地县级以下详细地址。
     */
    private String stlc;

    /**
     * 测站代表点所在地的行政区划代码。行政区划代码编码按gb /t 2260执行。
     */
    private String addvcd;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public Timestamp getTm() {
        return tm;
    }

    public void setTm(Timestamp tm) {
        this.tm = tm;
    }

    public BigDecimal getRtValue() {
        return rtValue;
    }

    public void setRtValue(BigDecimal rtValue) {
        this.rtValue = rtValue;
    }

    public BigDecimal getTriggerValue() {
        return triggerValue;
    }

    public void setTriggerValue(BigDecimal triggerValue) {
        this.triggerValue = triggerValue;
    }

    public BigDecimal getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(BigDecimal thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getWarnLevel() {
        return warnLevel;
    }

    public void setWarnLevel(Integer warnLevel) {
        this.warnLevel = warnLevel;
    }

    public String getWarnType() {
        return warnType;
    }

    public void setWarnType(String warnType) {
        this.warnType = warnType;
    }

    public Timestamp getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(Timestamp triggerTime) {
        this.triggerTime = triggerTime;
    }

    public String getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(String sendStatus) {
        this.sendStatus = sendStatus;
    }

    public Timestamp getResolveTime() {
        return resolveTime;
    }

    public void setResolveTime(Timestamp resolveTime) {
        this.resolveTime = resolveTime;
    }

    public String getHandleStatus() {
        return handleStatus;
    }

    public void setHandleStatus(String handleStatus) {
        this.handleStatus = handleStatus;
    }

    public String getSendTargetType() {
        return sendTargetType;
    }

    public void setSendTargetType(String sendTargetType) {
        this.sendTargetType = sendTargetType;
    }

    public String getWarnContent() {
        return warnContent;
    }

    public void setWarnContent(String warnContent) {
        this.warnContent = warnContent;
    }

    public String getNotifyFailReason() {
        return notifyFailReason;
    }

    public void setNotifyFailReason(String notifyFailReason) {
        this.notifyFailReason = notifyFailReason;
    }

    public String getRvnm() {
        return rvnm;
    }

    public void setRvnm(String rvnm) {
        this.rvnm = rvnm;
    }

    public String getHnnm() {
        return hnnm;
    }

    public void setHnnm(String hnnm) {
        this.hnnm = hnnm;
    }

    public String getBsnm() {
        return bsnm;
    }

    public void setBsnm(String bsnm) {
        this.bsnm = bsnm;
    }

    public BigDecimal getLgtd() {
        return lgtd;
    }

    public void setLgtd(BigDecimal lgtd) {
        this.lgtd = lgtd;
    }

    public BigDecimal getLttd() {
        return lttd;
    }

    public void setLttd(BigDecimal lttd) {
        this.lttd = lttd;
    }

    public String getStlc() {
        return stlc;
    }

    public void setStlc(String stlc) {
        this.stlc = stlc;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }
}
