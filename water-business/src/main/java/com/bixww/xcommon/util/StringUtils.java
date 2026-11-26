package com.bixww.xcommon.util;

import cn.hutool.core.util.StrUtil;

import java.util.List;

public class StringUtils extends StrUtil {
    /**
     * 1. 基础分割（单个分隔符，默认过滤空值+去前后空格）
     * @param source 源字符串（可为null，返回空列表）
     * @param separator 分隔符（如 ",", "|", " " 等）
     * @return 分割后的字符串列表
     */
    public static List<String> split(String source, String separator) {
        return split(source, separator, true, true);
    }



    public static boolean isNotBlank(CharSequence str) {
        if (StrUtil.isNotBlank(str)) {
            if ("null".equalsIgnoreCase(str.toString())) {
                return false;
            } else {
                return true;
            }
        }
        return false;
    }

    /**
     * 去掉所有类型的空格，包括常规 ASCII 空白（空格、制表符、换行）,全角空格
     * @param input
     * @return
     */
    public static String trimAllTypes(String input) {
        if (input == null) return "";
        int start = 0, end = input.length();
        while (start < end && isSpaceChar(input.charAt(start))) start++;
        while (end > start && isSpaceChar(input.charAt(end - 1))) end--;
        return input.substring(start, end);
    }

    private static boolean isSpaceChar(char c) {
        return c == ' ' || c == '\u3000' || Character.isWhitespace(c);
    }

}
