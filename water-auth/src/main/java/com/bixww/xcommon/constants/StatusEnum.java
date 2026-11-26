package com.bixww.xcommon.constants;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通用状态枚举（支持三态表示：数字编码/英文编码/中文描述）
 */
public enum StatusEnum {
    // 基础状态
    ENABLED(1, "enabled", "正常"),
    DISABLED(0, "disabled", "禁用"),
    DELETED(-1, "deleted", "已删除"),
    LOCKED(2, "locked", "锁定"),
    EXPIRED(3, "expired", "已到期"),

    // 操作状态
    SUCCESS(200, "success", "成功"),
    FAILURE(400, "failure", "失败"),
    TIMEOUT(408, "timeout", "超时");

    private final int numCode;    // 数字编码（数据库存储建议用此列）
    private final String code;    // 英文编码（API交互使用）
    private final String desc;    // 中文描述（界面显示）

    StatusEnum(int numCode, String code, String desc) {
        this.numCode = numCode;
        this.code = code;
        this.desc = desc;
    }

    public int getNumCode() {
        return numCode;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 通过数字编码获取枚举
     */
    public static StatusEnum fromNumCode(int numCode) {
        for (StatusEnum status : values()) {
            if (status.numCode == numCode) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的数字状态码: " + numCode);
    }

    /**
     * 通过英文编码获取枚举
     */
    public static StatusEnum fromCode(String code) {
        for (StatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的英文状态码: " + code);
    }

    /**
     * 判断是否为成功状态
     */
    public boolean isSuccess() {
        return this == SUCCESS;
    }

    /**
     * 判断是否为失败状态
     */
    public boolean isFailure() {
        return this == FAILURE;
    }

    /**
     * 判断是否为可用状态
     */
    public boolean isAvailable() {
        return this == ENABLED;
    }

    /**
     * 获取所有可用状态（非禁用/删除/锁定/到期）
     */
    public static List<StatusEnum> getAvailableStatuses() {
        return Arrays.stream(values())
                .filter(StatusEnum::isAvailable)
                .collect(Collectors.toList());
    }
}