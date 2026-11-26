package com.bixww.forecast.api.utils;// File: RainfallRunoffNash.java
import java.util.Arrays;

public class RainfallRunoffNash {

    /** 计算阶乘（整数） */
    private static double factorial(int m) {
        if (m < 0) throw new IllegalArgumentException("m < 0");
        double v = 1.0;
        for (int i = 2; i <= m; i++) v *= i;
        return v;
    }

    /**
     * 生成 Nash 单位线（离散化）
     * @param n 级联池数（建议整数 >=1）
     * @param k 均匀水力时间尺度（单位与 dt 相同）
     * @param dt 时间步长（例如小时或分钟，单位自定）
     * @param len 输出 IUH 长度（点数），通常选足够长以包住尾部
     * @return IUH 数组，已标准化（积分近似 = 1）
     */
    public static double[] nashIUH(int n, double k, double dt, int len) {
        if (n < 1) throw new IllegalArgumentException("n must >=1");
        double[] u = new double[len];
        // 使用 Nash 连续解析式： u(t) = t^(n-1) * exp(-t/k) / (k^n * (n-1)!)
        // 离散化：在每个时间点 t = i*dt 取样，然后最后正规化使和*dt = 1
        for (int i = 0; i < len; i++) {
            double t = i * dt; // 从 0 开始
            // for t==0 and n>1, t^(n-1) = 0 -> u[0]=0 (常见)
            double val;
            if (t == 0.0 && n == 1) {
                // n==1 时 u(0) = 1/k * exp(0) / 1 -> 1/k
                val = 1.0 / k;
            } else {
                val = Math.pow(t, n - 1) * Math.exp(-t / k) / (Math.pow(k, n) * factorial(n - 1));
            }
            u[i] = val;
        }
        // 归一化（数值积分近似）：使 sum(u)*dt == 1
        double sum = 0.0;
        for (double v : u) sum += v;
        if (sum * dt != 0.0) {
            for (int i = 0; i < u.length; i++) u[i] = u[i] / (sum * dt);
        }
        return u;
    }

    /**
     * 离散卷积： runoff[t] = sum_{tau=0..t} excess[rho] * IUH[t - rho] * dt
     * @param excess 降雨（或有效降雨）序列（长度 M）
     * @param iuh 单位线（已标准化）长度 L
     * @param dt 时间步长（与 iuh 生成时相同）
     * @return runoff 数组 长度 = M + L - 1
     */
    public static double[] convolve(double[] excess, double[] iuh, double dt) {
        int M = excess.length;
        int L = iuh.length;
        int outLen = M + L - 1;
        double[] out = new double[outLen];
        Arrays.fill(out, 0.0);
        for (int i = 0; i < M; i++) {
            double r = excess[i];
            if (r == 0.0) continue;
            for (int j = 0; j < L; j++) {
                out[i + j] += r * iuh[j] * dt;
            }
        }
        return out;
    }

    // 简单演示
    public static void main(String[] args) {
        // 假设时间步 dt = 1.0小时，hyetograph 单位 = mm/hour（或 mm/小时）
        double dt = 1.0;
        // 示例有效降雨：一个 3 小时强降雨脉冲（单位 mm/h）
        double[] excessRain = new double[] {0.0, 20.0, 40.0, 25.0, 0.0, 0.0};

        // 生成 Nash IUH：n=3, k=2.0 (小时), 长度 20
        double[] iuh = nashIUH(3, 2.0, dt, 20);

        double[] runoff = convolve(excessRain, iuh, dt);

        System.out.println("excessRain: " + Arrays.toString(excessRain));
        System.out.println("IUH (first 10):");
        for (int i = 0; i < Math.min(10, iuh.length); i++) System.out.printf(" t=%d: %.6f%n", i, iuh[i]);
        System.out.println("runoff:");
        for (int i = 0; i < runoff.length; i++) {
            System.out.printf(" t=%d: %.6f%n", i, runoff[i]);
        }

        // 找峰值时间
        double peak = -1; int pidx = -1;
        for (int i = 0; i < runoff.length; i++) {
            if (runoff[i] > peak) { peak = runoff[i]; pidx = i; }
        }
        System.out.printf("Peak runoff = %.6f at t=%d (time units)\n", peak, pidx);
    }
}
