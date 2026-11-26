package com.bixww.notify.voicecall.dto;

/**
 * 语音通话详情实体类
 * 用于映射阿里云 QueryCallDetailByCallId 返回的 data 字符串中的 JSON 结构
 */
public class CallDetail {

    /**
     * 主叫号码（拨打方）
     */
    private String caller;

    /**
     * 通话开始时间，格式 yyyy-MM-dd HH:mm:ss
     */
    private String startDate;

    /**
     * 通话状态描述，如 502 等状态码含义
     */
    private String stateDesc;

    /**
     * 通话时长，单位秒，0 表示未接通
     */
    private Integer duration;

    /**
     * 主叫号码显示的号码（显号）
     */
    private String callerShowNumber;

    /**
     * 通话请求的接收时间，格式 yyyy-MM-dd HH:mm:ss
     */
    private String gmtCreate;

    /**
     * 通话状态码，如 OK、502 等，具体含义参考运营商回执
     */
    private String state;

    /**
     * 通话结束时间，格式 yyyy-MM-dd HH:mm:ss
     */
    private String endDate;

    /**
     * 被叫号码显示的号码（显号）
     */
    private String calleeShowNumber;

    /**
     * B 路响铃开始时间，格式 yyyy-MM-dd HH:mm:ss
     */
    private String bRingTime;

    /**
     * B 路响铃结束时间，格式 yyyy-MM-dd HH:mm:ss
     */
    private String bEndTime;

    /**
     * 被叫号码（接听方）
     */
    private String callee;

    // =================== getter & setter ===================

    public String getCaller() {
        return caller;
    }

    public void setCaller(String caller) {
        this.caller = caller;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStateDesc() {
        return stateDesc;
    }

    public void setStateDesc(String stateDesc) {
        this.stateDesc = stateDesc;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getCallerShowNumber() {
        return callerShowNumber;
    }

    public void setCallerShowNumber(String callerShowNumber) {
        this.callerShowNumber = callerShowNumber;
    }

    public String getGmtCreate() {
        return gmtCreate;
    }

    public void setGmtCreate(String gmtCreate) {
        this.gmtCreate = gmtCreate;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getCalleeShowNumber() {
        return calleeShowNumber;
    }

    public void setCalleeShowNumber(String calleeShowNumber) {
        this.calleeShowNumber = calleeShowNumber;
    }

    public String getbRingTime() {
        return bRingTime;
    }

    public void setbRingTime(String bRingTime) {
        this.bRingTime = bRingTime;
    }

    public String getbEndTime() {
        return bEndTime;
    }

    public void setbEndTime(String bEndTime) {
        this.bEndTime = bEndTime;
    }

    public String getCallee() {
        return callee;
    }

    public void setCallee(String callee) {
        this.callee = callee;
    }
}
