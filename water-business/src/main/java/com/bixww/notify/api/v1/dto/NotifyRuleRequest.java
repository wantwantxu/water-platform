package com.bixww.notify.api.v1.dto;

import java.util.List;

public class NotifyRuleRequest extends NotifyTplParams{
    private List<Integer> ruleId;
    private String targetType;      //对内或是对外或其它
    private String warnLogId;      //需要关联的业务ID
    /**
     * 指定发送的通知级别；为空时仅发送最低级别并创建升级任务
     */
    private Integer sendLevel;
    /**
     * 强制使用的单一通知渠道代码（对应 {@code NotifyMethodEnum#getCode()}，如 VOICE_CALL）。
     * 为空时按规则路由配置的所有渠道发送；非空时仅发送该渠道（接收人仍取规则配置）。
     * 典型场景：人工手动点击"发通知"时强制只拨语音电话。
     */
    private String forceMethod;
    /**
     * 是否为人工手动触发。true 时跳过规则频率限制。
     */
    private Boolean manual;

    /**
     * 累计窗口小时数（雨量 1/3/6h、涨幅等）。语音模板区分「几小时累计」时使用。
     */
    private Integer duration;

    public List<Integer> getRuleId() {
        return ruleId;
    }

    public void setRuleId(List<Integer> ruleId) {
        this.ruleId = ruleId;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getWarnLogId() {
        return warnLogId;
    }

    public void setWarnLogId(String warnLogId) {
        this.warnLogId = warnLogId;
    }

    public Integer getSendLevel() {
        return sendLevel;
    }

    public void setSendLevel(Integer sendLevel) {
        this.sendLevel = sendLevel;
    }

    public String getForceMethod() {
        return forceMethod;
    }

    public void setForceMethod(String forceMethod) {
        this.forceMethod = forceMethod;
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
        return "NotifyRuleRequest{" +
                "ruleId=" + ruleId +
                ", warnType='" + getWarnType() + '\'' +
                ", targetType='" + targetType + '\'' +
                ", warnLogId='" + warnLogId + '\'' +
                ", duration=" + duration +
                "} " + super.toString();
    }

}
