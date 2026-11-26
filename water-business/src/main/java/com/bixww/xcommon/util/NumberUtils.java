package com.bixww.xcommon.util;

import java.math.BigDecimal;

public class NumberUtils extends cn.hutool.core.util.NumberUtil {
    // 除法运算默认精度
    private static final int DEF_DIV_SCALE = 10;

    /**
     * 使用bigdecimal的精确加法
     * @param value1
     * @param value2
     * @return
     */
    public static double add(double value1, double value2) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.add(b2).doubleValue();
    }


    /**
     * 使用bigdecimal的精确减法
     */
    public static double sub(double value1, double value2) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.subtract(b2).doubleValue();
    }

    /**
     * 使用bigdecimal的精确乘法
     */
    public static double mul(double value1, double value2) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.multiply(b2).doubleValue();
    }


    /**
     * 使用bigdecimal的精确除法
     */
    public static double div(double value1, double value2) {
        return div(value1, value2, DEF_DIV_SCALE);
    }

    public static double div(double value1, double value2, int scale) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.divide(b2, scale, BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    /**
     * 加1
     * @return
     */
    public static int increment(Integer value){
        if(null == value){
            return 1;
        }
        return value + 1;
    }

    public static int decrement(Integer value){
        if(null == value){
            return 0;
        }
        return value - 1;
    }
}
