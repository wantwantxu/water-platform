package com.bixww.forecast.objects.config;

import lombok.Getter;

/**
 * 列清预报模型类型
 */
@Getter
public enum ForecastModelType {

    /** 新安江 */
    XAJ(1, "xaj", "新安江"),

    /** 上下游 */
    UPDOWN(3, "updown", "上下游关系法"),

    /** api */
    API(2, "api", "API"),

    /** 地貌单位线 */
    GIUH(4, "giuh", "地貌单位线"),

    /** 一维水动力 */
    HYDROD1D(5, "hydrod1D", "一维水动力"),

    /** 马斯京根 */
    MUSKINGUM(6, "muskingum", "马斯京根");

    private final int id;
    private final String code;
    private final String desc;

    ForecastModelType(int id, String code, String desc) {
        this.id = id;
        this.code = code;
        this.desc = desc;
    }

    /** 通过 id 获取 */
    public static ForecastModelType fromId(int id) {
        for (ForecastModelType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return null;
    }

    /** 通过 code 获取 */
    public static ForecastModelType fromCode(String code) {
        for (ForecastModelType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
