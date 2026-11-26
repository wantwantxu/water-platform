package com.bixww.notify.voicecall.dto;

/**
 * 阿里云语音回执回调返回结果对象
 */
public class AliyunVoiceCallbackResponse {

    /**
     * 0 表示处理成功
     */
    private int code;

    /**
     * 提示信息，一般为“成功”
     */
    private String msg;

    public AliyunVoiceCallbackResponse() {
    }


    public AliyunVoiceCallbackResponse(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * 工厂方法：成功返回
     */
    public static AliyunVoiceCallbackResponse ok() {
        return new AliyunVoiceCallbackResponse(0, "成功");
    }

    /**
     * 工厂方法：失败返回（可选扩展）
     */
    public static AliyunVoiceCallbackResponse fail(String message) {
        return new AliyunVoiceCallbackResponse(1, message);
    }
}
