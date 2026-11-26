package com.bixww.sl.conf;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 测站类型枚举
 *
 * PP:  "雨量站"
 * ZQ:  "河道水文站"(水位+流量+雨量)
 * ZZ:  "河道水位站"
 * RR:  "水库水文站"
 * MM:  "气象站"
 * BB:  "蒸发站"
 * DD:  "堰闸水文站"
 * DP:  "泵站"
 * SS:  "墒情站"
 * ZG:  "地下水站"
 * ZB:  "分洪水位站"
 * ZP:  "水位雨量站"(水位+雨量)
 * ZC:  "山洪水位站"
 * ZD:  "山洪水位雨量站”(水位+雨量)
 * PB:  "山洪雨量站"(雨量)
 */
public enum Sttp {

    PP("PP", "雨量站"),
    ZQ("ZQ", "河道水文站"),
    ZZ("ZZ", "河道水位站"),
    RR("RR", "水库水文站"),
    MM("MM", "气象站"),
    BB("BB", "蒸发站"),
    DD("DD", "堰闸水文站"),
    DP("DP", "泵站"),
    SS("SS", "墒情站"),
    ZG("ZG", "地下水站"),
    ZB("ZB", "分洪水位站"),
    ZP("ZP", "水位雨量站"),
    RP("RP", "雨量+水位站"),
    PB("PB", "山洪雨量站"),
    ZC("ZC", "山洪水位站"),
    ZD("ZD", "山洪水位雨量站");

    private final String code;
    private final String desc;

    Sttp(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    // ==========================
    // 分类静态方法（返回 List<String>）
    // ==========================

    /**
     * 所有水位站 code
     */
    public static List<String> waterStations() {
        return Arrays.stream(values())
                .filter(s -> s == ZZ || s == ZQ || s == RR || s == ZB || s == ZP || s == ZC || s == ZD)
                .map(Sttp::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 所有雨量站 code
     */
    public static List<String> rainfallStations() {
        return Arrays.stream(values())
                .filter(s -> s == PP || s == ZP || s == ZD || s == PB || s == RP || s == ZQ)
                .map(Sttp::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 所有水位+雨量站 code
     */
    public static List<String> waterAndRainStations() {
        return Arrays.stream(values())
                .filter(s -> s == ZP || s == ZD || s == ZQ || s == RP)
                .map(Sttp::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 所有山洪站 code
     */
    public static List<String> flashFloodStations() {
        return Arrays.stream(values())
                .filter(s -> s == PB || s == ZC || s == ZD)
                .map(Sttp::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 所有水库水文站 code
     */
    public static List<String> reservoirStations() {
        return Arrays.stream(values())
                .filter(s -> s == RR)
                .map(Sttp::getCode)
                .collect(Collectors.toList());
    }
}
