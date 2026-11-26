package com.bixww.notify.voicecall.config;

public enum CallStatus {
    // 基础状态
    CALLING("100", "呼叫中"),
    ANSWERED("200", "已接听"),
    NO_ANSWER("300", "未接听"),
    FAILED("400", "呼叫失败"),
    HANGUP("500", "已挂断"),
    
    // 业务状态
    PLAYING("600", "播放中"),
    PLAY_COMPLETED("700", "播放完成"),
    KEY_INTERRUPTED("800", "按键中断"),
    KEY_COMPLETED("900", "按键完成"),
    
    // 结果状态
    SUCCESS("100000", "呼叫成功"),
    USER_BUSY("100001", "用户忙"),
    NO_RESPONSE("100002", "无应答"),
    REJECTED("100003", "拒接"),
    POWER_OFF("100004", "关机"),
    INVALID_NUMBER("100005", "空号"),
    OUT_OF_SERVICE("100006", "停机"),
    LINE_BUSY("100007", "占线"),
    NO_SERVICE("100008", "不在服务区"),
    CALL_LIMITED("100009", "呼叫限制"),
    SYSTEM_ERROR("100010", "系统错误"),
    NUMBER_ERROR("100011", "号码错误"),
    BLACKLIST("100012", "黑名单"),
    CARRIER_LIMIT("100013", "运营商限制"),
    TIMEOUT("100014", "呼叫超时"),
    INSUFFICIENT_BALANCE("100015", "余额不足"),
    ARREARAGE("100016", "欠费停机");

    private final String code;
    private final String description;

    public static CallStatus fromCode(String code) {
        if (code == null) return null;
        for (CallStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

    CallStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}