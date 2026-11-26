package com.bixww.duty.config;

import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 全量预警类型枚举（内置所有业务组合）
 */
public final class WarnType {

    /**
     * 历史用途：部分「超限」配置把无上界写成 9999。
     * 偏低类（低电压、枯水黄橙红等）禁止再把用户阈值与该占位混用，偏低阈值应只存 thresholdMax。
     * 字段约定见 {@link ThresholdFields}。
     */
    public static final double MAX_THRESHOLD = 9999;

    //===================== 枚举定义（所有类型+业务组合） =====================//
    @Getter
    public enum Type {
        /*======= 基础预警 =======*/
        WATER_OVER("water_overThreshold", "水位超阈值"),
        FLOW_OVER("flow_overThreshold", "流量超阈值"),
        RAIN_OVER_1H("rain_overThreshold_1h", "1h雨量超阈值"),
        RAIN_OVER_3H("rain_overThreshold_3h", "3h雨量超阈值"),
        RAIN_OVER_6H("rain_overThreshold_6h", "6h雨量超阈值"),

        RAIN_EXCEPTION("rain_exception", "雨量异常"),

        /*======= 四色预警 =======*/
        WATER_BLUE("water_blue", "水位蓝色预警"),
        WATER_YELLOW("water_yellow", "水位黄色预警"),
        WATER_ORANGE("water_orange", "水位橙色预警"),
        WATER_RED("water_red", "水位红色预警"),
        FLOW_BLUE("flow_blue", "流量蓝色预警"),
        FLOW_YELLOW("flow_yellow", "流量黄色预警"),
        FLOW_ORANGE("flow_orange", "流量橙色预警"),
        FLOW_RED("flow_red", "流量红色预警"),

        /*======= 涨幅预警 =======*/
        WATER_RISE_1H("water_rise_1h", "1小时水位涨幅"),
        WATER_RISE_3H("water_rise_3h", "3小时水位涨幅"),
        WATER_RISE_12H("water_rise_12h", "12小时水位涨幅"),
        FLOW_RISE_1H("flow_rise_1h", "1小时流量涨幅"),
        FLOW_RISE_3H("flow_rise_3h", "3小时流量涨幅"),
        FLOW_RISE_12H("flow_rise_12h", "12小时流量涨幅"),

        /*======= 缺报预警 =======*/
        PERIODIC_MISSING("periodic_missing", "段制报汛"),
        CONTINUOUS_MISSING("continuous_missing", "连续缺报"),
        HEARTBEAT_MISSING("heartBeat_missing", "缺平安报"),

        /*======= 流域预警 =======*/
        BASIN_WATER("basin_water_overThreshold", "流域水位超阈值"),
        BASIN_FLOW("basin_flow_overThreshold", "流域流量超阈值"),
        BASIN_RAIN("basin_rain_overThreshold", "流域雨量超阈值"),

        /*======= 低电压 =======*/
        LOW_VOLTAGE("low_voltage", "低电压"),

        /*======= 阈值分级 =======*/
        WATER_DRY("water_dry", "水位偏枯"),
        WATER_DRY_YELLOW("water_dry_yellow", "水位枯水黄色预警"),
        WATER_DRY_ORANGE("water_dry_orange", "水位枯水橙色预警"),
        WATER_DRY_RED("water_dry_red", "水位枯水红色预警"),
        WATER_START_RISE("water_start_rise", "水位起涨"),
        WATER_VISIBLE_RISE("water_visible_rise", "水位明显上涨"),
        WATER_OVER_WARNING("water_over_warning", "水位超警戒"),
        WATER_OVER_GUARANTEE("water_over_guarantee", "水位超保证"),
        FLOW_DRY("flow_dry", "流量偏枯"),
        FLOW_DRY_YELLOW("flow_dry_yellow", "流量枯水黄色预警"),
        FLOW_DRY_ORANGE("flow_dry_orange", "流量枯水橙色预警"),
        FLOW_DRY_RED("flow_dry_red", "流量枯水红色预警"),
        FLOW_START_RISE("flow_start_rise", "流量起涨"),
        FLOW_VISIBLE_RISE("flow_visible_rise", "流量明显上涨"),
        FLOW_OVER_WARNING("flow_over_warning", "流量超警戒"),
        FLOW_OVER_GUARANTEE("flow_over_guarantee", "流量超保证"),

        /*======= 水电站专用预警 =======*/
        POWERSTATION_WATER_OVER("powerStation_water_over", "水电站水位超阈值"),
        POWERSTATION_FLOW_OVER("powerStation_flow_over", "水电站流量超阈值"),
        POWERSTATION_FLOW_UP("powerStation_flow_up", "水电站流量涨幅超阈值"),
        POWERSTATION_FLOW_DOWN("powerStation_flow_down", "水电站流量降幅超阈值"),
        POWERSTATION_WATER_CHANGE("powerStation_water_rise", "水电站水位跳变"),


        /*======= 预定义业务组合 =======*/
        // 涨幅类
        ALL_RAIN(
                Arrays.asList(RAIN_OVER_1H, RAIN_OVER_3H, RAIN_OVER_6H),
                "全部雨量预警"
        ),
        // 涨幅类
        ALL_RISES(
                Arrays.asList(WATER_RISE_1H, WATER_RISE_3H, WATER_RISE_12H,
                        FLOW_RISE_1H, FLOW_RISE_3H, FLOW_RISE_12H),
                "全部涨幅预警"
        ),
        WATER_RISES(
                Arrays.asList(WATER_RISE_1H, WATER_RISE_3H, WATER_RISE_12H),
                "水位涨幅预警"
        ),
        FLOW_RISES(
                Arrays.asList(FLOW_RISE_1H, FLOW_RISE_3H, FLOW_RISE_12H),
                "流量涨幅预警"
        ),
        // 流域类
        ALL_BASIN(
                Arrays.asList(BASIN_FLOW, BASIN_WATER, BASIN_RAIN),
                "全部流域预警"
        ),
        // 缺报类
        ALL_MISSING(
                Arrays.asList(PERIODIC_MISSING, CONTINUOUS_MISSING, HEARTBEAT_MISSING),
                "全部缺报预警"
        ),
        // 洪水超阈值（起涨～超保），不含枯水
        ALL_OVER(
                Arrays.asList(WATER_START_RISE, WATER_VISIBLE_RISE, WATER_OVER_WARNING, WATER_OVER_GUARANTEE,
                        FLOW_START_RISE, FLOW_VISIBLE_RISE, FLOW_OVER_WARNING, FLOW_OVER_GUARANTEE),
                "全部超阈值预警"
        ),
        // 枯水四级：偏枯 / 黄 / 橙 / 红（水位+流量）
        ALL_DRY_COLORS(
                Arrays.asList(WATER_DRY, WATER_DRY_YELLOW, WATER_DRY_ORANGE, WATER_DRY_RED,
                        FLOW_DRY, FLOW_DRY_YELLOW, FLOW_DRY_ORANGE, FLOW_DRY_RED),
                "全部枯水预警"
        ),
        // 水电站类
        ALL_POWERSTATION (
                Arrays.asList(POWERSTATION_WATER_OVER, POWERSTATION_FLOW_OVER, POWERSTATION_FLOW_UP, POWERSTATION_FLOW_DOWN),
                    "全部水电站预警"
        ),

        // 四色预警类
        ALL_COLORS(
                Arrays.asList(WATER_BLUE, WATER_YELLOW, WATER_ORANGE, WATER_RED,
                        FLOW_BLUE, FLOW_YELLOW, FLOW_ORANGE, FLOW_RED),
                "全部四色预警"
        ),
        WATER_COLORS(
                Arrays.asList(WATER_BLUE, WATER_YELLOW, WATER_ORANGE, WATER_RED),
                "水位四色预警"
        ),
        FLOW_COLORS(
                Arrays.asList(FLOW_BLUE, FLOW_YELLOW, FLOW_ORANGE, FLOW_RED),
                "流量四色预警"
        );

        private final String code;
        private final String desc;
        private final List<Type> groupMembers;

        // 普通枚举构造
        Type(String code, String desc) {
            this.code = code;
            this.desc = desc;
            this.groupMembers = Collections.singletonList(this);
        }

        // 组合枚举构造
        Type(List<Type> members, String desc) {
            this.code = null; // 组合枚举无独立code
            this.desc = desc;
            this.groupMembers = Collections.unmodifiableList(members);
        }

        /**
         * 获取该类型对应的所有数据库编码（自动处理组合枚举）
         */
        public List<String> getCodes() {
            return groupMembers.stream()
                    .map(Type::getCode)
                    .collect(Collectors.toList());
        }

        public String getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    //========================= 全局工具方法 =========================//

    /**
     * 获取预定义的业务组合（如所有涨幅预警）
     */
    public static List<String> getBusinessCodes(Type businessGroup) {
        return businessGroup.getCodes();
    }

    /**
     * 通过编码获取描述（兼容历史代码）
     */
    public static String getDesc(String code) {
        return CODE_MAP.getOrDefault(code, "未知预警类型");
    }

    //========================= 初始化 =========================//
    private static final Map<String, String> CODE_MAP = new HashMap<>();

    static {
        // 注册所有独立枚举（非组合枚举）
        for (Type type : Type.values()) {
            if (type.code != null) {
                CODE_MAP.put(type.code, type.desc);
            }
        }
    }
}