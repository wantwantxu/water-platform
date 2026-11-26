package com.bixww.forecast.objects.config;

import lombok.Getter;

import java.util.Arrays;

/**
 * 列清预报模型参数
 */
@Getter
public enum ForecastModelParam {
    /** 上游来水，单位：立方米/秒 */
    UPSTREAM_INFLOW("upstreamInflow", "上游来水"),

    /** 传播时间，单位：小时 */
    TRAVEL_TIME("travelTime", "传播时间"),

    /** 基本径流，单位：立方米/秒 */
    BASE_RUNOFF("baseRunoff", "基本径流");

    /** 参数编码（用于 API 或数据库存储） */
    private final String code;

    /** 参数描述（用于前端显示或日志） */
    private final String description;

    ForecastModelParam(String code, String description) {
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
     * 根据 code 获取枚举
     */
    public static ForecastModelParam fromCode(String code) {
        for (ForecastModelParam param : values()) {
            if (param.code.equals(code)) {
                return param;
            }
        }
        throw new IllegalArgumentException("Unknown ForecastModelParam code: " + code);
    }

    /** 校验是否存在枚举 */
    public static boolean exists(String code) {
        return Arrays.stream(ForecastModelParam.values())
                .anyMatch(p -> p.code.equals(code));
    }
}
