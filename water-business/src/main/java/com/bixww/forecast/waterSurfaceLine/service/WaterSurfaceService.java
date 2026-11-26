package com.bixww.forecast.waterSurfaceLine.service;

import com.bixww.forecast.waterSurfaceLine.dto.CrossSection;
import com.bixww.forecast.waterSurfaceLine.dto.Point;
import com.bixww.forecast.waterSurfaceLine.mapper.RiverCrossSectionMapper;
import com.bixww.forecast.waterSurfaceLine.mapper.RiverRoughnessMapper;
import com.bixww.forecast.waterSurfaceLine.model.RiverRoughness;
import com.bixww.forecast.waterSurfaceLine.model.WaterSurfaceLine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

@Service
public class WaterSurfaceService {

    @Autowired
    private RiverCrossSectionMapper riverCrossSectionMapper;

    @Autowired
    private RiverRoughnessMapper riverRoughnessMapper;

    private static final double G = 9.81;

    /**
     * 从上游水位 + 流量，向下游计算水面线（Standard Step Method）
     *
     * @param objectsId 河段 ID
     * @param q         流量 m³/s
     * @param upstreamWaterLevel 上游已知控制水位
     */
    public List<WaterSurfaceLine> computeFromUpstream(String objectsId, double q, double upstreamWaterLevel) {

        List<CrossSection> sections =
                riverCrossSectionMapper.findByObjectsIdOrderByChainageAsc(objectsId);
        if (sections == null || sections.size() < 2) {
            throw new IllegalArgumentException("断面数量不足");
        }

        List<WaterSurfaceLine> result = new ArrayList<>();

        // 设置上游第一个断面水位
        CrossSection first = sections.get(0);
        result.add(newPoint(first.getChainage(), upstreamWaterLevel));

        double currentH = upstreamWaterLevel;

        // 从上游 → 下游逐步计算
        for (int i = 0; i < sections.size() - 1; i++) {
            CrossSection csUp = sections.get(i);
            CrossSection csDown = sections.get(i + 1);

            double dx = chainageDistance(csUp, csDown);

            // 用能量方程求下游水位
            double nextH = solveDownstreamWaterLevel(csUp, csDown, q, currentH, dx);

            result.add(newPoint(csDown.getChainage(), nextH));

            currentH = nextH;
        }

        return result;
    }

    // 计算下游水位 h_down
    private double solveDownstreamWaterLevel(
            CrossSection csUp, CrossSection csDown,
            double Q, double hUp, double dx
    ) {

        double Eup = computeSpecificEnergy(csUp, Q, hUp);

        // 目标方程 f(hd) = E_up - (E_down + hf) = 0
        Function<Double, Double> f = hd -> {
            double Edown = computeSpecificEnergy(csDown, Q, hd);
            double Sf = computeEnergySlope(csDown, Q, hd);
            double hf = Sf * dx;
            return Eup - (Edown + hf);
        };

        // 采用二分 + 割线混合求解
        double bedMin = minBedElevation(csDown.getProfile());
        double lo = bedMin + 0.001;
        double hi = hUp + 5.0;

        double flo = f.apply(lo);
        double fhi = f.apply(hi);
        int expand = 0;

        while (flo * fhi > 0 && expand < 10) {
            hi += 5.0;
            fhi = f.apply(hi);
            expand++;
        }

        if (flo * fhi > 0) return hUp; // fallback

        for (int iter = 0; iter < 60; iter++) {
            double mid = 0.5 * (lo + hi);
            double fm = f.apply(mid);

            if (Math.abs(fm) < 1e-4) return mid;

            if (flo * fm < 0) {
                hi = mid;
                fhi = fm;
            } else {
                lo = mid;
                flo = fm;
            }
        }
        return 0.5 * (lo + hi);
    }

    // ============================================================
    //      水力学基础计算
    // ============================================================

    private double computeSpecificEnergy(CrossSection cs, double Q, double h) {
        double A = area(cs.getProfile(), h);
        if (A <= 0) return h;
        double v = Q / A;
        return h + v * v / (2 * G);
    }

    private double computeEnergySlope(CrossSection cs, double Q, double h) {
        double A = area(cs.getProfile(), h);
        double P = wettedPerimeter(cs.getProfile(), h);
        if (A <= 0 || P <= 0) return 0;
        double R = A / P;
        double n = effectiveManning(cs.getChainage(),
                riverRoughnessMapper.findByChainage(cs.getChainage()));
        return Math.pow(Q * n / (A * Math.pow(R, 2.0 / 3.0)), 2);
    }


    // ============================================================
    //      断面积分 - 面积、湿周、几何计算
    // ============================================================

    private double area(List<Point> pts, double H) {
        double sum = 0;
        for (int i = 0; i < pts.size() - 1; i++) {
            Point p1 = pts.get(i);
            Point p2 = pts.get(i + 1);
            double z1 = p1.z - H;
            double z2 = p2.z - H;

            if (z1 < 0 && z2 < 0) {  // 全淹没
                sum += 0.5 * (H - p1.z + H - p2.z) * (p2.x - p1.x);
            } else if (z1 < 0 && z2 >= 0) {
                double t = z1 / (z1 - z2);
                double xi = p1.x + t * (p2.x - p1.x);
                double d = H - p1.z;
                sum += 0.5 * d * (xi - p1.x);
            } else if (z1 >= 0 && z2 < 0) {
                double t = z1 / (z1 - z2);
                double xi = p1.x + t * (p2.x - p1.x);
                double d = H - p2.z;
                sum += 0.5 * d * (p2.x - xi);
            }
        }
        return sum;
    }

    private double wettedPerimeter(List<Point> pts, double H) {
        double P = 0;
        for (int i = 0; i < pts.size() - 1; i++) {
            Point a = pts.get(i);
            Point b = pts.get(i + 1);
            double z1 = a.z - H, z2 = b.z - H;

            if (z1 < 0 && z2 < 0) {
                P += Math.hypot(b.x - a.x, b.z - a.z);
            }
        }
        return P;
    }

    private double minBedElevation(List<Point> pts) {
        return pts.stream().mapToDouble(p -> p.z).min().orElse(0);
    }

    // 面积加权糙率（更准确）
    private double effectiveManning(String chainage, List<RiverRoughness> segs) {
        if (segs == null || segs.isEmpty()) return 0.035;
        double sum = 0;
        double w = 0;
        for (RiverRoughness r : segs) {
            double dx = r.getToX() - r.getFromX();
            if (dx > 0) {
                sum += r.getN() * dx;
                w += dx;
            }
        }
        return w == 0 ? 0.035 : sum / w;
    }

    private double chainageDistance(CrossSection a, CrossSection b) {
        try {
            return Math.abs(parseChainage(b.getChainage()) -
                            parseChainage(a.getChainage()));
        } catch (Exception e) {
            return 100.0; // fallback
        }
    }

    private double parseChainage(String s) {
        if (s.contains("+")) {
            String[] arr = s.split("\\+");
            return Integer.parseInt(arr[0]) * 1000 + Integer.parseInt(arr[1]);
        }
        return Double.parseDouble(s);
    }

    private WaterSurfaceLine newPoint(String chainage, double h) {
        WaterSurfaceLine w = new WaterSurfaceLine();
        w.setChainage(chainage);
        w.setWaterLevel(h);
        return w;
    }
}
