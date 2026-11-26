package com.bixww.forecast.giuh.utils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// 定义带有 x 和 y 属性的对象
public class DataPoint {
    private double x;
    private double y;

    public DataPoint(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    // 计算给定流量对应的水位
    public static double calculateWaterLevel(List<DataPoint> data, double flow) {
        // 对 data 根据 x 属性进行降序排序
        Collections.sort(data, Comparator.comparingDouble(DataPoint::getX).reversed());
        // 在数据中找到合适的位置进行插值
        for (int i = 0; i < data.size() - 1; i++) {
           DataPoint currentData = data.get(i);
           DataPoint nextData = data.get(i + 1);

            double currentFlow = currentData.getX();
            double nextFlow = nextData.getX();

            if (flow <= currentFlow && flow >= nextFlow) {
                // 线性插值计算水位
                double currentLevel = currentData.getY();
                double nextLevel = nextData.getY();

                double flowDiff = nextFlow - currentFlow;
                double levelDiff = nextLevel - currentLevel;

                double level = currentLevel + ((flow - currentFlow) / flowDiff) * levelDiff;

                return level;
            }
        }

        // 如果流量超出数据范围，返回最接近的水位值
        if (flow < data.get(data.size() - 1).getX()) {
            return data.get(data.size() - 1).getY(); // 如果低于数据中最小流量，则返回最小水位
        } else {
            return data.get(0).getY(); // 如果高于数据中最大流量，则返回最大水位
        }
    }



        public static void main(String[] args) {
            List<DataPoint> myData = new ArrayList<>();
            myData.add(new DataPoint(1.0, 10.0));
            myData.add(new DataPoint(2.0, 20.0));
            myData.add(new DataPoint(3.0, 30.0));
            // 添加更多数据

            double flow = 5.0;   //要计算的流量
            double waterLevel = calculateWaterLevel(myData, flow);
            System.out.println("流量 " + flow + " 对应的水位是 " + waterLevel);
        }

}


