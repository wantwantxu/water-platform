package com.bixww.notify.voicecall.dto;


/**
 * 阿里云语音通话回执 DTO
 */
public class AliyunVoiceCallbackDTO {

    /**
     * 呼叫结果状态码。
     * 例如：200003。
     * 状态码说明请参考阿里云文档。
     */
    private String status_code;

    /**
     * 被叫号码。
     * 示例：130****0000。
     */
    private String callee;

    /**
     * 被叫响铃时间，即发起外呼后被叫开始响铃的时间。
     * 示例：2021-04-28 10:02:40。
     * 若被叫未响铃，则该字段为空。
     */
    private String ring_time;

    /**
     * 通话时长，单位为秒。
     * 示例："10"，未接通为 "0"。
     */
    private String duration;

    /**
     * 话单类型。
     * 可能值：
     * - voice：普通话单
     * - asr：ASR话单
     * - smart_transfer：智能外呼转接话单
     */
    private String voice_type;

    /**
     * 呼叫发起时间，即云通信向运营商发起通话的时间。
     * 示例：2021-04-28 10:02:34。
     */
    private String originate_time;

    /**
     * 通话接通时间，即被叫接起电话的时间。
     * 示例：2021-04-28 10:03:40，未接通则为空。
     */
    private String b_start_time;

    /**
     * 通话结束时间。
     * 示例：2021-04-28 10:03:40。
     */
    private String end_time;

    /**
     * 呼叫 ID。
     * 示例：122628733198^10942206****。
     */
    private String call_id;

    /**
     * 主叫号码。
     * 示例：0571****0000。
     */
    private String caller;

    /**
     * 结果描述。
     * 示例：执行完成。
     */
    private String status_msg;

    /**
     * 扩展字段，用于回传自定义参数。
     * 该字段在调用 API 时传入，回执中原样返回。
     * 示例：PROD#2021042810271227129999192500610008S#new#MYBK****。
     */
    private String out_id;

    /**
     * 被叫 DTMF（按键）值。
     * 示例：1。
     */
    private String dtmf;

    /**
     * 通话类型。
     * 可选值：
     * - LOCAL：市话
     * - PROVINCE：省内长途
     * - DOMESTIC：国内长途
     * - INTERNATIONAL：国际长途
     */
    private String toll_type;

    public String getStatus_code() {
        return status_code;
    }

    public void setStatus_code(String status_code) {
        this.status_code = status_code;
    }

    public String getCallee() {
        return callee;
    }

    public void setCallee(String callee) {
        this.callee = callee;
    }

    public String getRing_time() {
        return ring_time;
    }

    public void setRing_time(String ring_time) {
        this.ring_time = ring_time;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getVoice_type() {
        return voice_type;
    }

    public void setVoice_type(String voice_type) {
        this.voice_type = voice_type;
    }

    public String getOriginate_time() {
        return originate_time;
    }

    public void setOriginate_time(String originate_time) {
        this.originate_time = originate_time;
    }

    public String getB_start_time() {
        return b_start_time;
    }

    public void setB_start_time(String b_start_time) {
        this.b_start_time = b_start_time;
    }

    public String getEnd_time() {
        return end_time;
    }

    public void setEnd_time(String end_time) {
        this.end_time = end_time;
    }

    public String getCall_id() {
        return call_id;
    }

    public void setCall_id(String call_id) {
        this.call_id = call_id;
    }

    public String getCaller() {
        return caller;
    }

    public void setCaller(String caller) {
        this.caller = caller;
    }

    public String getStatus_msg() {
        return status_msg;
    }

    public void setStatus_msg(String status_msg) {
        this.status_msg = status_msg;
    }

    public String getOut_id() {
        return out_id;
    }

    public void setOut_id(String out_id) {
        this.out_id = out_id;
    }

    public String getDtmf() {
        return dtmf;
    }

    public void setDtmf(String dtmf) {
        this.dtmf = dtmf;
    }

    public String getToll_type() {
        return toll_type;
    }

    public void setToll_type(String toll_type) {
        this.toll_type = toll_type;
    }
}
