package com.bixww.duty.dto;

import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.StringUtils;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知模板需要的关键参数
 */
public class NotifyParamsDTO {
    private List<Integer> ruleId;
    private Integer warnLogId;
    private String warnType;
    private String warnName;
    private String stcd;
    private String stnm;
    private BigDecimal triggerValue;    //触发报警值
    private BigDecimal rtValue;    //监测值
    private BigDecimal thresholdValue;  //阈值
    private String tm;              //监测时间
    private String targetType;      //通知分类，内部/外部
    /**
     * 是否为人工手动触发。true 时跳过自动发送的去重拦截、强制走语音渠道，
     * 并在发送成功后更新处置状态。
     */
    private Boolean manual;
    /** 累计窗口小时数（雨量 1/3/6h 等），透传给语音模板 */
    private Integer duration;

    public List<Integer> getRuleId() {
        return ruleId;
    }

    public Integer getWarnLogId() {
        return warnLogId;
    }

    public void setWarnLogId(Integer warnLogId) {
        this.warnLogId = warnLogId;
    }

    public void setRuleId(List<Integer> ruleId) {
        this.ruleId = ruleId;
    }

    public String getWarnType() {
        return warnType;
    }

    public void setWarnType(String warnType) {
        this.warnType = warnType;
    }

    public String getWarnName() {
        if(StringUtils.isNotBlank(warnName)){
            return warnName;
        }
        return WarnTypeEnum.getDesc(this.getWarnType());
    }

    public void setWarnName(String warnName) {
        this.warnName = warnName;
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

    public BigDecimal getTriggerValue() {
        return triggerValue;
    }

    public void setTriggerValue(BigDecimal triggerValue) {
        this.triggerValue = triggerValue;
    }

    public BigDecimal getRtValue() {
        return rtValue;
    }

    public void setRtValue(BigDecimal rtValue) {
        this.rtValue = rtValue;
    }

    public BigDecimal getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(BigDecimal thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Boolean getManual() {
        return manual;
    }

    public void setManual(Boolean manual) {
        this.manual = manual;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    @Override
    public String toString() {
        return "NotifyParamsDTO{" +
                "ruleId=" + ruleId +
                ", warnLogId=" + warnLogId +
                ", warnType='" + warnType + '\'' +
                ", warnName='" + warnName + '\'' +
                ", stcd='" + stcd + '\'' +
                ", stnm='" + stnm + '\'' +
                ", rtValue='" + rtValue + '\'' +
                ", triggerValue=" + triggerValue +
                ", thresholdValue=" + thresholdValue +
                ", duration=" + duration +
                ", tm=" + tm +
                ", targetType='" + targetType + '\'' +
                '}';
    }

}
