package com.bixww.business.abac.model;

/**
 * 测站属性枚举 - 用于ABAC策略表达式中的属性引用
 * <p>
 * 每个枚举值对应测站表(st_stbprp_b)中的一个属性列，
 * 策略表达式中使用 name 进行引用，如: basin_code:CHANGJIANG
 */
public enum StationAttribute {

    TYPE("type", "测站类型"),
    BASIN_CODE("basin_code", "流域编码"),
    BASIN_NAME("basin_name", "流域名称"),
    REGION_CODE("region_code", "行政区划编码"),
    RIVER_NAME("river_name", "所在河流");

    private final String name;
    private final String description;

    StationAttribute(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据属性名获取枚举值
     */
    public static StationAttribute fromName(String name) {
        if (name == null) {
            return null;
        }
        for (StationAttribute attr : values()) {
            if (attr.name.equalsIgnoreCase(name)) {
                return attr;
            }
        }
        return null;
    }

    /**
     * 将策略表达式中的属性名映射为数据库列名
     */
    public String getColumnName() {
        switch (this) {
            case TYPE:
                return "sttp";
            case BASIN_CODE:
                return "bsnm"; // st_stbprp_b 无 bscd 列，用 bsnm（流域名称）替代
            case BASIN_NAME:
                return "bsnm";
            case REGION_CODE:
                return "addvcd";
            case RIVER_NAME:
                return "rvnm";
            default:
                return null;
        }
    }
}
