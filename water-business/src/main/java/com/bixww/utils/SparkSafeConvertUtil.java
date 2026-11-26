package com.bixww.utils;

import java.math.BigDecimal;

/**
 * 安全转换工具类（替代原 SparkSafeConvertUtil，移除 Spark 依赖）
 */
public class SparkSafeConvertUtil {

    public static Double safeGetDouble(BigDecimal v) {
        if (v == null) {
            return null;
        }
        return v.doubleValue();
    }

    /**
     * 将对象安全转换为 BigDecimal
     */
    public static BigDecimal convertToDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Double) return BigDecimal.valueOf((Double) value);
        if (value instanceof Integer) return BigDecimal.valueOf((Integer) value);
        if (value instanceof Long) return BigDecimal.valueOf((Long) value);
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}
