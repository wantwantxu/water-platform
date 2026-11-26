package com.bixww.forecast.xaj.hydrologicalModel;

import com.bixww.forecast.xaj.hydrologicalModelHelper.ParameterValidation;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * 汇流计算结果
 *
 * Created by Wenxuan on 2016/1/11.
 */
@SuppressWarnings("SpellCheckingInspection")
@Schema(description = "汇流计算结果")
public class RunoffConcentrationResult {
    /**
     * 序列长度
     */
    @Schema(description ="序列长度", name = "序列长度")
    public final int Length;

    /**
     * 地表径流序列
     */
    @Schema(description ="地表径流序列", name = "地表径流序列")
    public double[] QRS;

    /**
     * 壤中流序列
     */
    @Schema(description ="壤中流序列", name = "壤中流序列")
    public double[] QRSS;

    /**
     * 地下径流序列
     */
    @Schema(description ="地下径流序列", name = "地下径流序列")
    public double[] QRG;

    /**
     * 总径流序列
     */
    @Schema(description ="总径流序列", name = "总径流序列")
    public double[] Q;

    /**
     * @param n 序列长度
     */
    public RunoffConcentrationResult(int n) {
        QRS = new double[n];
        QRSS = new double[n];
        QRG = new double[n];
        Q = new double[n];
        Length = n;
    }

    /**
     * @param QRS 地表径流序列
     * @param QRSS 壤中流序列
     * @param QRG 地下径流序列
     * @param Q 总径流序列
     */
    public RunoffConcentrationResult(double[] QRS, double[] QRSS,
                                     double[] QRG, double[] Q) {
        this.Length = ParameterValidation.CheckIdenticalLength(QRS, QRSS, QRG, Q);

        this.QRS = QRS;
        this.QRSS = QRSS;
        this.QRG = QRG;
        this.Q = Q;
    }

    /**
     * 在总径流上叠加基流
     * @param baseflow 初始基流值（m³/s）
     * @param recessionCoeff 衰减系数（0~1之间）
     * @return 新的 RunoffConcentrationResult（不会修改原对象）
     */
    public RunoffConcentrationResult addBaseflow(double baseflow, double recessionCoeff) {
        if (recessionCoeff < 0 || recessionCoeff > 1) {
            throw new IllegalArgumentException("recessionCoeff 必须在 0~1 之间");
        }

        double[] newQ = new double[Length];
        for (int i = 0; i < Length; i++) {
            double bf = baseflow * Math.pow(recessionCoeff, i);
            newQ[i] = this.Q[i] + bf;
        }

        return new RunoffConcentrationResult(QRS.clone(), QRSS.clone(), QRG.clone(), newQ);
    }
}
