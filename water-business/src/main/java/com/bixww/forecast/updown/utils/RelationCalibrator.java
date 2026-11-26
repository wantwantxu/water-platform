package com.bixww.forecast.updown.utils;

import com.bixww.forecast.updown.model.SsFcstUpdownRelation;
import com.bixww.sl.mapper.StRiverRMapper;
import com.bixww.sl.model.StRiverR;

import java.util.List;

public class RelationCalibrator {
    private StRiverRMapper riverMapper;
    private static final int STEP_MIN = 5; // 滞时步长

    public static Double pickElem(StRiverR r, String elem) {
        if ("Q".equalsIgnoreCase(elem)) return r.getQ() == null ? null : r.getQ().doubleValue();
        if ("Z".equalsIgnoreCase(elem)) return r.getZ() == null ? null : r.getZ().doubleValue();
        return null;
    }

    // ======= 拟合与统计函数 =======
    public static double[] fitLinear(List<Double> x, List<Double> y) {
        int n = x.size();
        double sx = 0, sy = 0, sxx = 0, sxy = 0;
        for (int i = 0; i < n; i++) {
            double xi = x.get(i), yi = y.get(i);
            sx += xi;
            sy += yi;
            sxx += xi * xi;
            sxy += xi * yi;
        }
        double a = (n * sxy - sx * sy) / (n * sxx - sx * sx + 1e-12);
        double b = (sy - a * sx) / n;
        return new double[]{a, b};
    }

    public static List<Double> predictLinear(List<Double> x, double[] c) {
        return x.stream().map(v -> c[0] * v + c[1]).collect(java.util.stream.Collectors.toList());
    }

    /**
     * 一元二次回归 y = a*x^2 + b*x + c
     * 返回参数数组 [a, b, c]
     */
    public static double[] fitQuad(List<Double> x, List<Double> y) {
        int n = x.size();
        // 正规方程矩阵
        double sumX = 0, sumX2 = 0, sumX3 = 0, sumX4 = 0;
        double sumY = 0, sumXY = 0, sumX2Y = 0;

        for (int i = 0; i < n; i++) {
            double xi = x.get(i);
            double yi = y.get(i);
            double xi2 = xi * xi;
            double xi3 = xi2 * xi;
            double xi4 = xi3 * xi;

            sumX += xi;
            sumX2 += xi2;
            sumX3 += xi3;
            sumX4 += xi4;
            sumY += yi;
            sumXY += xi * yi;
            sumX2Y += xi2 * yi;
        }

        // 解正规方程组
        double[][] A = {
                {sumX4, sumX3, sumX2},
                {sumX3, sumX2, sumX},
                {sumX2, sumX, n}
        };
        double[] B = {sumX2Y, sumXY, sumY};

        return solve3x3(A, B);
    }

    public static List<Double> predictQuad(List<Double> x, double[] c) {
        return x.stream().map(v -> c[0] * v + c[1]).collect(java.util.stream.Collectors.toList());
    }

    /**
     * 皮尔逊相关系数 [-1,1]
     */
    public static double pearson(List<Double> x, List<Double> y) {
        int n = x.size();
        double meanX = x.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double meanY = y.stream().mapToDouble(Double::doubleValue).average().orElse(0);

        double num = 0, denX = 0, denY = 0;
        for (int i = 0; i < n; i++) {
            double dx = x.get(i) - meanX;
            double dy = y.get(i) - meanY;
            num += dx * dy;
            denX += dx * dx;
            denY += dy * dy;
        }
        return num / Math.sqrt(denX * denY + 1e-12); // 防止除零
    }

    /**
     * 决定系数 R^2
     */
    public static double rSquared(List<Double> obs, List<Double> sim) {
        int n = obs.size();
        double mean = obs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double ssTot = 0, ssRes = 0;
        for (int i = 0; i < n; i++) {
            double yi = obs.get(i);
            double fi = sim.get(i);
            ssTot += (yi - mean) * (yi - mean);
            ssRes += (yi - fi) * (yi - fi);
        }
        return 1 - ssRes / (ssTot + 1e-12);
    }

    /**
     * 解 3x3 线性方程组 A * x = B
     */
    public static double[] solve3x3(double[][] A, double[] B) {
        // 高斯消元法（简化版）
        int n = 3;
        double[][] M = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, M[i], 0, n);
            M[i][n] = B[i];
        }

        for (int i = 0; i < n; i++) {
            // 主元
            double pivot = M[i][i];
            if (Math.abs(pivot) < 1e-12) continue;
            for (int j = i; j <= n; j++) {
                M[i][j] /= pivot;
            }
            for (int k = 0; k < n; k++) {
                if (k == i) continue;
                double factor = M[k][i];
                for (int j = i; j <= n; j++) {
                    M[k][j] -= factor * M[i][j];
                }
            }
        }
        return new double[]{M[0][n], M[1][n], M[2][n]};
    }

    /**
     * 根据率定结果，给定上游水位预测下游流量
     */
    public static double forecast(double z, SsFcstUpdownRelation cfg) {
        return cfg.getA() * z * z + cfg.getB() * z + cfg.getC();
    }

    // NSE（Nash–Sutcliffe efficiency coefficient）
    public static double nse(List<Double> obs, List<Double> sim) {
        if (obs == null || sim == null || obs.size() != sim.size() || obs.isEmpty()) {
            System.out.println("⚠️ 数据不合法: obs.size=" + (obs == null ? "null" : obs.size()) +
                    ", sim.size=" + (sim == null ? "null" : sim.size()));
            return Double.NaN;
        }

        double meanObs = obs.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double numerator = 0.0;   // SSE
        double denominator = 0.0; // Var(obs)

        for (int i = 0; i < obs.size(); i++) {
            double o = obs.get(i);
            double s = sim.get(i);
            numerator += Math.pow(o - s, 2);
            denominator += Math.pow(o - meanObs, 2);
        }

        double nse = denominator == 0 ? Double.NaN : 1 - (numerator / denominator);

        // 打印调试日志
        System.out.println("===== NSE Debug =====");
        System.out.println("样本数 n = " + obs.size());
        System.out.println("观测均值 meanObs = " + meanObs);
        System.out.println("分子 SSE = " + numerator);
        System.out.println("分母 Var(obs) = " + denominator);
        System.out.println("NSE = " + nse);
        System.out.println("=====================");

        return nse;
    }

    /**
     * 恢复拟合系数到原始量纲
     * @param coef   归一化后的系数
     * @param meanX  原始 X 均值
     * @param stdX   原始 X 标准差
     * @param modelType LINEAR 或 QUAD
     */
    public static double[] restoreCoef(double[] coef, double meanX, double stdX, String modelType) {
        if ("QUAD".equalsIgnoreCase(modelType)) {
            // coef[0]*x'^2 + coef[1]*x' + coef[2]
            // 其中 x' = (x-meanX)/stdX
            double aN = coef[0];
            double bN = coef[1];
            double cN = coef.length > 2 ? coef[2] : 0;

            double A = aN / (stdX * stdX);
            double B = (-2 * aN * meanX / (stdX * stdX)) + (bN / stdX);
            double C = (aN * meanX * meanX) / (stdX * stdX) - (bN * meanX / stdX) + cN;

            return new double[]{A, B, C};
        } else {
            // 线性： coef[0]*x' + coef[1]
            double aN = coef[0];
            double bN = coef.length > 1 ? coef[1] : 0;

            double A = aN / stdX;
            double B = bN - aN * meanX / stdX;
            return new double[]{A, B};
        }
    }

    /**
     * 单点预测
     * @param x 输入值（原始的 X）
     * @param coef 系数
     * @param modelType LINEAR 或 QUAD
     */
    public static double predictOne(double x, double[] coef, String modelType) {
        if ("QUAD".equalsIgnoreCase(modelType)) {
            double a = coef[0], b = coef[1], c = coef.length > 2 ? coef[2] : 0;
            return a * x * x + b * x + c;
        } else {
            double a = coef[0], b = coef.length > 1 ? coef[1] : 0;
            return a * x + b;
        }
    }
    public static double score(List<Double> obs, List<Double> sim) {
        if (obs == null || sim == null || obs.size() != sim.size() || obs.isEmpty()) {
            return Double.NaN;
        }
        double sumSq = 0.0;
        for (int i = 0; i < obs.size(); i++) {
            double diff = obs.get(i) - sim.get(i);
            sumSq += diff * diff;
        }
        return Math.sqrt(sumSq / obs.size()); // RMSE 越小越好
    }


}
