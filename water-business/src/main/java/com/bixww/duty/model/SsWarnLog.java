package com.bixww.duty.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报警记录表 Entity 类
 */
@TableName("ss_warn_log")  // 映射到数据库的表名
public class SsWarnLog implements Serializable {

    @TableId(type = IdType.AUTO)  // 自动增长的主键
    private Integer id;

    private String stcd;  // 测站编码

    private String stnm;  // 测站名称

    private LocalDateTime tm;  // 监测时间

    private BigDecimal triggerValue;  // 实际触发值

    private BigDecimal rtValue;  // 监测值

    private BigDecimal thresholdValue;  // 报警阈值

    private String unit;  // 单位，mm、m 等

    private Integer warnLevel;  // 报警等级，1=红, 2=橙, 3=黄, 4=蓝

    private String warnType;  // 报警类型，如 rain, water_level, device_offline 等

    private String addvcd;  // 影响的行政区划代码

    private String addvnm;  // 影响的行政区划名称

    private LocalDateTime triggerTime;  // 报警触发时间

    private String sendStatus;  // 通知发送状态，0=未发, 1=已发, 2=失败

    private LocalDateTime resolveTime;  // 报警解除时间

    private String handleStatus;  // 处置状态

    private Integer duration;  // 持续时间（分钟），报警持续多久，自动计算

    private LocalDateTime handleTime;   //处置时间

    private String sendTargetType;   //发送目标对象类型

    /** 通知失败原因（配置缺失、无规则、渠道/平台错误等），成功发送后清空 */
    private String notifyFailReason;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public LocalDateTime getTm() {
        return tm;
    }

    public void setTm(LocalDateTime tm) {
        this.tm = tm;
    }

    public BigDecimal getTriggerValue() {
        return triggerValue;
    }

    public void setTriggerValue(BigDecimal triggerValue) {
        this.triggerValue = triggerValue;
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

    public BigDecimal getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(BigDecimal thresholdValue) {
        this.thresholdValue = thresholdValue;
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

    public LocalDateTime getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(LocalDateTime triggerTime) {
        this.triggerTime = triggerTime;
    }

    public String getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(String sendStatus) {
        this.sendStatus = sendStatus;
    }

    public LocalDateTime getResolveTime() {
        return resolveTime;
    }

    public void setResolveTime(LocalDateTime resolveTime) {
        this.resolveTime = resolveTime;
    }

    public String getHandleStatus() {
        return handleStatus;
    }

    public void setHandleStatus(String handleStatus) {
        this.handleStatus = handleStatus;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public LocalDateTime getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(LocalDateTime handleTime) {
        this.handleTime = handleTime;
    }

    public BigDecimal getRtValue() {
        return rtValue;
    }

    public void setRtValue(BigDecimal rtValue) {
        this.rtValue = rtValue;
    }

    public String getSendTargetType() {
        return sendTargetType;
    }

    public void setSendTargetType(String sendTargetType) {
        this.sendTargetType = sendTargetType;
    }

    public String getNotifyFailReason() {
        return notifyFailReason;
    }

    public void setNotifyFailReason(String notifyFailReason) {
        this.notifyFailReason = notifyFailReason;
    }
}
