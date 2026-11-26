package com.bixww.duty.config;

import lombok.Getter;

/**
 * 报警配置启用状态枚举
 */
@Getter
public enum ConfigStatusEnum {

    ENABLED(1, "启用"),
    DISABLED(0, "禁用");

    private final int code;
    private final String desc;

    ConfigStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ConfigStatusEnum of(int code) {
        for (ConfigStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的配置状态: " + code);
    }
}
