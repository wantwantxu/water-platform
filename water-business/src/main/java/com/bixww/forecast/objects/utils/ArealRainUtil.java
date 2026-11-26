package com.bixww.forecast.objects.utils;

import com.bixww.forecast.objects.dto.ArealRainDto;
import com.bixww.forecast.objects.dto.ModelInput;

import java.util.List;

public class ArealRainUtil {

    /**
     * 将面雨量结果转成 double[]，同时生成对应长度的蒸发数组（默认 0）
     */
    public static ModelInput convertToModelInput(List<Double> rainList) {
        int n = rainList.size();

        double[] rainfall = new double[n];  // 雨量数组
        double[] evaporation = new double[n]; // 蒸发数组，默认 0

        for (int i = 0; i < n; i++) {
            rainfall[i] = rainList.get(i) != null ? rainList.get(i) : 0.0;
            evaporation[i] = 0.0; // 默认 0
        }

        return new ModelInput(rainfall, evaporation);
    }
}
