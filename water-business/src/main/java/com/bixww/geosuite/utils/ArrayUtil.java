package com.bixww.geosuite.utils;

import java.util.Arrays;

public class ArrayUtil {
    // 深拷贝二维数组
    public static double[][] deepCopy(double[][] original) {
        double[][] result = new double[original.length][];
        for (int i = 0; i < original.length; i++) {
            result[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return result;
    }
}
