package com.bixww.forecast.waterSurfaceLine.service;

import com.bixww.forecast.waterSurfaceLine.dto.AreaWetPerimeter;
import com.bixww.forecast.waterSurfaceLine.dto.Point;

import java.util.List;

public class HydraulicCalc {
    public static AreaWetPerimeter calcAreaWetPerimeter(List<Point> points, double waterLevel) {
        double area = 0, perimeter = 0;
        for (int i = 0; i < points.size() - 1; i++) {
            double y1 = Math.min(waterLevel - points.get(i).z, 0);
            double y2 = Math.min(waterLevel - points.get(i+1).z, 0);
            double dx = points.get(i+1).x - points.get(i).x;
            area += (y1 + y2) / 2 * dx;
            perimeter += Math.sqrt(dx*dx + (y2 - y1)*(y2 - y1));
        }
        return new AreaWetPerimeter(){{
            this.area = area; this.perimeter = perimeter;
        }};
    }

    // 曼宁公式
    public static double calcSf(double Q, AreaWetPerimeter aw, double n) {
        double R = aw.area / aw.perimeter;
        return Math.pow(n*Q/(aw.area*Math.pow(R, 2.0/3.0)), 2);
    }

    // 能量计算
    public static double calcEnergy(double z, double Q, double area) {
        return z + Q*Q/(2*9.81*area*area);
    }
}
