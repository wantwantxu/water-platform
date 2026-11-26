package com.bixww.xcommon.constants;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 全量预警类型枚举（内置所有业务组合）
 */
public final class WarnTypeEnum {

    public static final double MAX_THRESHOLD = 9999;

    //===================== 枚举定义（所有类型+业务组合） =====================//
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
        VOLTAGE_OVER_THRESHOLD("voltage_over_threshold", "电压超阈值"),
        CURRENT_OVER_THRESHOLD("current_over_threshold", "电流超阈值"),
        GATE_OPEN_OVER_THRESHOLD("gate_open_over_threshold", "闸门开度超阈值"),

        /*======= 阈值分级 =======*/
        WATER_DRY("water_dry", "水位干涸"),
        WATER_START_RISE("water_start_rise", "水位起涨"),
        WATER_VISIBLE_RISE("water_visible_rise", "水位明显上涨"),
        WATER_OVER_WARNING("water_over_warning", "水位超警戒"),
        WATER_OVER_GUARANTEE("water_over_guarantee", "水位超保证"),
        FLOW_DRY("flow_dry", "流量干涸"),
        FLOW_START_RISE("flow_start_rise", "流量起涨"),
        FLOW_VISIBLE_RISE("flow_visible_rise", "流量明显上涨"),
        FLOW_OVER_WARNING("flow_over_warning", "流量超警戒"),
        FLOW_OVER_GUARANTEE("flow_over_guarantee", "流量超保证"),

        GATE_WATER_LEVEL_FRONT_OVER_THRESHOLD("gate_water_level_front_over_threshold", "闸前水位超阈值"),
        GATE_WATER_LEVEL_BACK_OVER_THRESHOLD("gate_water_level_back_over_threshold", "闸后水位超阈值"),
        /*======= 水电站专用预警 =======*/
        POWERSTATION_WATER_OVER("powerStation_water_over", "水电站水位超阈值"),
        POWERSTATION_FLOW_OVER("powerStation_flow_over", "水电站流量超阈值"),
        POWERSTATION_FLOW_CHANGE("powerStation_flow_change", "水电站流量变幅超阈值"),
        POWERSTATION_FLOW_DROP("powerStation_flow_drop", "水电站流量降幅超阈值"),
        POWERSTATION_WATER_CHANGE("powerStation_water_rise", "水电站水位跳变"),

        /*======= 边缘网关报警 =======*/
        EDGE_OFFLINE("edge_offline", "边缘网关离线"),
        EDGE_DATA_ERROR("edge_data_error", "边缘网关数据异常"),
        EDGE_RUN_STATUS_ERROR("edge_run_status_error", "边缘网关运行状态异常"),
        EDGE_RESOURCE_OVER("edge_resource_over", "边缘网关资源超阈值"),


        /*======= 储能逆变报警 =======*/
        INVERTER_OFFLINE("inverter_offline", "储能逆变器离线"),

        /*======= 视频离线报警 =======*/
        VIDEO_OFFLINE("video_offline", "视频离线"),

        // 边缘网关组合预警
        ALL_EDGE(
                Arrays.asList(EDGE_OFFLINE, EDGE_DATA_ERROR, EDGE_RUN_STATUS_ERROR, EDGE_RESOURCE_OVER),
                "全部边缘网关预警"
        ),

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
        // 阈值类
        ALL_OVER(
                Arrays.asList(WATER_DRY, WATER_START_RISE, WATER_VISIBLE_RISE, WATER_OVER_WARNING, WATER_OVER_GUARANTEE, FLOW_DRY, FLOW_START_RISE, FLOW_VISIBLE_RISE, FLOW_OVER_WARNING, FLOW_OVER_GUARANTEE),
                "全部超阈值预警"
        ),
        // 水电站类
        ALL_POWERSTATION (
                Arrays.asList(POWERSTATION_WATER_OVER, POWERSTATION_FLOW_OVER, POWERSTATION_FLOW_CHANGE),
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

        public List<Type> getGroupMembers() {
            return groupMembers;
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

    public static boolean isMissingReport(String code) {
        return Type.PERIODIC_MISSING.getCode().equals(code)
                || Type.CONTINUOUS_MISSING.getCode().equals(code)
                || Type.HEARTBEAT_MISSING.getCode().equals(code);
    }

    public static boolean requiresMeasuredAndThreshold(String code) {
        return !isMissingReport(code);
    }

    public static String toTemplateKey(String code) {
        if (com.bixww.xcommon.util.StringUtils.isBlank(code)) {
            return code;
        }
        for (Type type : Type.values()) {
            if (type.code != null && type.code.equalsIgnoreCase(code)) {
                return type.name();
            }
        }
        return code.toUpperCase(Locale.ROOT);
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