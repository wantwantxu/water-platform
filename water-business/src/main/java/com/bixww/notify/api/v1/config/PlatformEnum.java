package com.bixww.notify.api.v1.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 短信/电话平台枚举
 */
public enum PlatformEnum {
    
    // 短信平台
    ALIYUN_SMS("阿里云短信", "SMS", "aliyun"),
    TENCENT_SMS("腾讯云短信", "SMS", "tencent"),
    HUAWEI_SMS("华为云短信", "SMS", "huawei"),
    YUNPIAN_SMS("云片短信", "SMS", "yunpian"),
    CHUANGLAN_SMS("创蓝短信", "SMS", "chuanglan"),
    
    // 电话平台
    ALIYUN_VOICE("阿里云语音", "VOICE", "aliyun"),
    TENCENT_VOICE("腾讯云语音", "VOICE", "tencent"),
    HUAWEI_VOICE("华为云语音", "VOICE", "huawei"),
    RONG_LIAN("容联云通讯", "VOICE", "ronglian"),
    YUNTONGXUN("云通讯", "VOICE", "yuntongxun");

    private final String name;        // 平台名称
    private final String type;        // 平台类型 SMS-短信 VOICE-语音
    private final String code;        // 平台编码

    PlatformEnum(String name, String type, String code) {
        this.name = name;
        this.type = type;
        this.code = code;
    }

    // Getter方法
    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    /**
     * 根据编码获取枚举
     */
    public static PlatformEnum getByCode(String code) {
        for (PlatformEnum platform : PlatformEnum.values()) {
            if (platform.getCode().equals(code)) {
                return platform;
            }
        }
        return null;
    }

    /**
     * 获取所有短信平台
     */
    public static List<PlatformEnum> getAllSmsPlatforms() {
        return Arrays.stream(values())
                .filter(p -> "SMS".equals(p.getType()))
                .collect(Collectors.toList());
    }

    /**
     * 获取所有语音平台
     */
    public static List<PlatformEnum> getAllVoicePlatforms() {
        return Arrays.stream(values())
                .filter(p -> "VOICE".equals(p.getType()))
                .collect(Collectors.toList());
    }
}