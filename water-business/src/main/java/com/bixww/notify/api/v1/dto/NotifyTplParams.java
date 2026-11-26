package com.bixww.notify.api.v1.dto;

import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.StringUtils;

/**
 * 通知模板需要的通用参数。
 * <p>渠道侧禁止把 null 抹成空串；缺参说明告警/配置源头有问题，应直接失败。
 * 缺报类无实测值/阈值，仅校验站码、站名、时间、类型。</p>
 * <p><b>重要：</b>{@link #requireAlarmFields()} 等校验必须走 getter，禁止直接读字段，
 * 避免子类若再次声明同名字段导致「set 到子类、校验读父类」的静默空值。</p>
 */
public class NotifyTplParams {
    private String warnType;
    private String stcd;
    private String stnm;
    private Double rtValue;    //监测值
    private Double triggerValue;    //触发值
    private Double thresholdValue;  //阈值
    private String tm;              //监测时间

    /**
     * 校验报警通知必填字段。缺任一字段抛 {@link IllegalArgumentException}。
     */
    public void requireAlarmFields() {
        requireText("stcd", getStcd());
        requireText("stnm", getStnm());
        requireText("tm", getTm());
        requireText("warnType", getWarnType());
        if (!requiresMeasuredAndThreshold()) {
            return;
        }
        if (getThresholdValue() == null) {
            throw new IllegalArgumentException("通知模板参数缺失：thresholdValue（阈值），stcd=" + getStcd()
                    + ", warnType=" + getWarnType());
        }
        if (resolveMeasuredValue() == null) {
            throw new IllegalArgumentException("通知模板参数缺失：triggerValue/rtValue（实测值），stcd=" + getStcd()
                    + ", warnType=" + getWarnType());
        }
    }

    /** 缺报类不需要阈值/实测值 */
    public boolean requiresMeasuredAndThreshold() {
        return WarnTypeEnum.requiresMeasuredAndThreshold(getWarnType());
    }

    /** 实测值：优先 triggerValue，否则 rtValue */
    public Double resolveMeasuredValue() {
        Double trigger = getTriggerValue();
        return trigger != null ? trigger : null;
    }

    public static void requireText(String field, String value) {
        if (!StringUtils.isNotBlank(value)) {
            throw new IllegalArgumentException("通知模板参数缺失：" + field);
        }
    }

    public String getWarnType() {
        return warnType;
    }

    public void setWarnType(String warnType) {
        this.warnType = warnType;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        if (stnm != null) {
            // 去除首尾空格（支持全角空格）
            this.stnm = StringUtils.trimAllTypes(stnm);
        }
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public Double getRtValue() {
        return rtValue;
    }

    public void setRtValue(Double rtValue) {
        this.rtValue = rtValue;
    }

    public Double getTriggerValue() {
        return triggerValue;
    }

    public void setTriggerValue(Double triggerValue) {
        this.triggerValue = triggerValue;
    }

    public Double getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(Double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }
}
