package com.bixww.geosuite.utils;

import java.util.ArrayList;
import java.util.List;

public class FormatContourData {

    public  static    double[][] convert(double[] lons, double[] lats, double[] rain) throws Exception {
        // 检查数据长度是否匹配
        if (rain.length != lats.length * lons.length) {
            throw new IllegalArgumentException("rain 数组长度必须等于 latLen * lonLen");
        }

        // 创建列表存储每个网格点的 [lon, lat, rain]
        List<double[]> dataList = new ArrayList<>();

        // 收集数据：遍历纬度和经度，组合为每个网格点的三元组
        for (int i = 0; i < lats.length; i++) {
            int latIndex = lats.length - 1 - i; // 反转纬度索引
            double lat = lats[latIndex];
            for (int j = 0; j < lons.length; j++) {
                int index = i * lons.length + j; // 注意：i 仍用于 rain 索引
                double lon = lons[j];
                double rainfall = rain[index];
                dataList.add(new double[]{lon, lat, rainfall});
            }
        }

        // 转换为 double[][]
        return dataList.toArray(new double[0][]);
    }
}
