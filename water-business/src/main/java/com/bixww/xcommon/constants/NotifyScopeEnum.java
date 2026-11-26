package com.bixww.xcommon.constants;

/**
 * 通知范围枚举：用于区分通知是对内、对外，还是全部。
 */
public enum NotifyScopeEnum {
    
    /**
     * 对内通知，如通知单位内部人员（如值班人员）
     */
    INTERNAL("internal", "对内通知"),
    
    /**
     * 对外通知，如通知相关责任人、乡镇政府等
     */
    EXTERNAL("external", "对外通知"),
    
    /**
     * 同时对内和对外通知
     */
    BOTH("both", "对内对外");

    private final String code;
    private final String description;

    NotifyScopeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据 code 获取枚举实例
     */
    public static NotifyScopeEnum fromCode(String code) {
        for (NotifyScopeEnum value : NotifyScopeEnum.values()) {
            if (value.code.equalsIgnoreCase(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("无效的通知范围编码: " + code);
    }
}
