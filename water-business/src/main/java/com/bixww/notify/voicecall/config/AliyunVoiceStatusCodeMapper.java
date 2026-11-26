package com.bixww.notify.voicecall.config;

import java.util.HashMap;
import java.util.Map;

/**
 * 阿里云语音通话状态码转换工具类（含单呼和双呼、运营商、系统错误码）
 */
public class AliyunVoiceStatusCodeMapper {

    private static final Map<String, String> STATUS_CODE_MAP = new HashMap<>();

    static {
        // ✅ 用户通话类
        STATUS_CODE_MAP.put("200000", "用户听完语音");
        STATUS_CODE_MAP.put("200001", "用户提前挂机未完整收听");
        STATUS_CODE_MAP.put("200002", "用户占线");
        STATUS_CODE_MAP.put("200003", "用户收到呼叫但未接听");
        STATUS_CODE_MAP.put("200004", "用户号码不合法");
        STATUS_CODE_MAP.put("200005", "被叫用户无法接通");
        STATUS_CODE_MAP.put("200006", "语音播放失败（铃声格式有误）");
        STATUS_CODE_MAP.put("200007", "用户无法接通（不在服务区）");
        STATUS_CODE_MAP.put("200008", "获取按键超时");
        STATUS_CODE_MAP.put("200010", "关机");
        STATUS_CODE_MAP.put("200011", "停机");

        // ✅ 通话过程类（双呼）
        STATUS_CODE_MAP.put("200100", "呼叫结束（双呼）");
        STATUS_CODE_MAP.put("200101", "正在接通主叫");
        STATUS_CODE_MAP.put("200102", "成功接通主叫，正在接通被叫");
        STATUS_CODE_MAP.put("200103", "呼叫建立，正在通话");
        STATUS_CODE_MAP.put("200104", "主叫号码受限");
        STATUS_CODE_MAP.put("200105", "被叫号码受限");
        STATUS_CODE_MAP.put("200111", "被叫无法接通（拒绝）");
        STATUS_CODE_MAP.put("200112", "被叫占线");
        STATUS_CODE_MAP.put("200113", "被叫收到呼叫但未接听");
        STATUS_CODE_MAP.put("200116", "被叫号码不合法");
        STATUS_CODE_MAP.put("200117", "来电显示号码不合法");
        STATUS_CODE_MAP.put("200118", "供应商时间段限呼");
        STATUS_CODE_MAP.put("200119", "供应商超频限呼");
        STATUS_CODE_MAP.put("200120", "被叫无法接通（不在服务区）");
        STATUS_CODE_MAP.put("200121", "呼叫超并发");

        // ✅ 其他功能类
        STATUS_CODE_MAP.put("200012", "呼损（呼叫受限）");
        STATUS_CODE_MAP.put("200130", "其他（无法识别）");

        // ✅ 按键输入类
        STATUS_CODE_MAP.put("300000", "DTMF按键消息");

        // ✅ 系统 / 网络 / 运营商错误
        STATUS_CODE_MAP.put("9996", "呼叫未建立或已结束（apus）");
        STATUS_CODE_MAP.put("999999", "系统错误");
        STATUS_CODE_MAP.put("500", "运营商错误");
        STATUS_CODE_MAP.put("400", "网元繁忙");
        STATUS_CODE_MAP.put("482", "被叫号码不可用");
        STATUS_CODE_MAP.put("476", "号码强制回收");
    }

    /**
     * 判断该状态码是否表示“已接听”
     *
     * @param code 状态码
     * @return true 表示已接听，false 表示未接听或失败
     */
    public static boolean isAnswered(String code) {
        return "200000".equals(code)
                || "200001".equals(code)
                || "200100".equals(code)
                || "200103".equals(code);
    }


    /**
     * 获取状态码对应的中文描述
     *
     * @param code 阿里云语音回执 status_code
     * @return 中文描述，如果未知则返回“未知状态码”
     */
    public static String getDescription(String code) {
        return STATUS_CODE_MAP.getOrDefault(code, "未知状态码");
    }
}
