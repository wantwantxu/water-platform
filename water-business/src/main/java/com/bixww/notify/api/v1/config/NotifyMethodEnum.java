package com.bixww.notify.api.v1.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通知方式枚举
 * 注：可根据业务需求扩展属性（如优先级、是否异步支持等）
 */
public enum NotifyMethodEnum {
    SMS("SMS", "短信通知", 1, true),
    EMAIL("EMAIL", "邮件通知", 3, true),
    DINGDING("DINGDING", "钉钉通知", 4, true),
    WECHAT("WECHAT", "微信通知", 5, false),
    WECHAT_WORK("WECHAT_WORK", "企业微信通知", 6, true),  // 新增企业微信
    VOICE_CALL("VOICE_CALL", "语音电话通知", 7, false),   // 新增语音电话
    APP_PUSH("APP_PUSH", "APP推送", 8, true);

    private final String code;          // 通知方式编码（唯一标识）
    private final String desc;          // 通知方式描述
    private final int priority;          // 优先级（数值越小优先级越高）
    private final boolean asyncSupported; // 是否支持异步发送

    NotifyMethodEnum(String code, String desc, int priority, boolean asyncSupported) {
        this.code = code;
        this.desc = desc;
        this.priority = priority;
        this.asyncSupported = asyncSupported;
    }

    // Getter 方法
    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isAsyncSupported() {
        return asyncSupported;
    }

    /**
     * 根据 code 获取枚举（忽略大小写）
     * @throws IllegalArgumentException 如果 code 无效
     */
    public static NotifyMethodEnum fromCode(String code) {
        for (NotifyMethodEnum method : NotifyMethodEnum.values()) {
            if (method.code.equalsIgnoreCase(code)) {
                return method;
            }
        }
        throw new IllegalArgumentException("无效的通知方式: " + code);
    }

    /**
     * 获取所有支持异步通知的方式
     */
    public static List<NotifyMethodEnum> getAsyncSupportedMethods() {
        return Arrays.stream(values())
                .filter(NotifyMethodEnum::isAsyncSupported)
                .collect(Collectors.toList());
    }
}