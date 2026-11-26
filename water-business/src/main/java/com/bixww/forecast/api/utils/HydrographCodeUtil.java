package com.bixww.forecast.api.utils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 单位线编码工具类
 * 编码格式：UH_{deltaT}_{basinCode}_{featureTag}_{checkCode}
 * 示例：UH_360_B001_RB_7
 */
public class HydrographCodeUtil {

    // 固定前缀
    private static final String PREFIX = "UH";

    // 特征标签映射（业务场景 -> 标签）
    private static final Map<String, String> FEATURE_TAG_MAPPING = new HashMap<String, String>() {{
        put("暴雨洪水", "RB");
        put("山洪", "SH");
        put("默认", "DF");
    }};

    // 允许的时段长度（分钟）
    private static final Set<Integer> ALLOWED_DELTA_T = new HashSet<>(Arrays.asList(60, 120, 180, 360, 720));

    // 编码正则表达式
    private static final Pattern CODE_PATTERN = Pattern.compile(
        "^UH_(\\d+)_([A-Za-z0-9]{3,10})_([A-Z]{2})_([0-9A-Z])$"
    );

    /**
     * 生成单位线编码
     * @param deltaT 时段长度（分钟）
     * @param basinCode 流域编码（3-10位字母/数字）
     * @param featureScene 特征场景（如"暴雨洪水"）
     * @return 生成的编码
     * @throws IllegalArgumentException 当参数不合法时抛出
     */
    public static String generateCode(int deltaT, String basinCode, String featureScene) {
        // 获取特征标签
        String featureTag = FEATURE_TAG_MAPPING.getOrDefault(featureScene, "RB");

        // 构建主体编码
        String mainCode = String.format("%s_%d_%s_%s", PREFIX, deltaT, basinCode, featureTag);

        // 拼接完整编码
        return mainCode;
    }

    /**
     * 解析编码，提取关键信息
     * @param code 单位线编码
     * @return 包含deltaT、basinCode、featureTag的Map
     * @throws IllegalArgumentException 当编码格式无效时抛出
     */
    public static Map<String, Object> parseCode(String code) {
        Matcher matcher = CODE_PATTERN.matcher(code);
        if (matcher.matches()) {
            Map<String, Object> result = new HashMap<>();
            result.put("deltaT", Integer.parseInt(matcher.group(1)));
            result.put("basinCode", matcher.group(2));
            result.put("featureTag", matcher.group(3));
            result.put("checkCode", matcher.group(4));
            result.put("featureScene", getFeatureSceneByTag(matcher.group(3)));
            return result;
        }

        throw new IllegalArgumentException("无法解析单位线编码：" + code);
    }

    /**
     * 根据特征标签获取对应的场景名称
     * @param featureTag 特征标签
     * @return 场景名称，未知标签返回"未知场景"
     */
    public static String getFeatureSceneByTag(String featureTag) {
        for (Map.Entry<String, String> entry : FEATURE_TAG_MAPPING.entrySet()) {
            if (entry.getValue().equals(featureTag)) {
                return entry.getKey();
            }
        }
        return "未知场景";
    }

    // 测试方法
    public static void main(String[] args) {
        // 生成编码
        String code = generateCode(360, "B001", "暴雨洪水");
        System.out.println("生成编码：" + code);

        // 解析编码
        Map<String, Object> codeInfo = parseCode(code);
        System.out.println("解析结果：" + codeInfo);
    }
}
    