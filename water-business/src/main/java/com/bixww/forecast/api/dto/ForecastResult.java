package com.bixww.forecast.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "洪水预报结果DTO")
public class ForecastResult {
    @Schema(description ="前期影响雨量(mm)", example = "10.5")
    private double pa;

    @Schema(description ="总降雨量(mm)", example = "50.0")
    private double pSum;

    @Schema(description ="径流总量(mm)", example = "30.0")
    private double rSum;

    @Schema(description ="滞时(小时)", example = "6.5")
    private double lagHours;

    @Schema(description ="单位线时段(h)", example = "1")
    private int deltaT;                 // 单位线时段(h)

    @Schema(description ="有效降雨过程线 ER[i]，mm")
    private List<Double> effectiveRain; // ER[i]，mm

    @Schema(description ="卷积后未平移的流量过程(m³/s)")
    private List<Double> dischargeRaw;  // 卷积后未平移的Q，m3/s

    @Schema(description ="平移后的流量过程(m³/s)")
    private List<Double> discharge;     // 平移后的Q，m3/s

    @Schema(description ="洪峰流量(m³/s)", example = "150.5")
    private double peakQ;

    @Schema(description ="洪峰在平移后流量过程线中的索引位置", example = "12")
    private int peakIndex;              // 平移后索引

    // 新增：流量过程线
    @Schema(description ="完整的流量过程线时间序列点列表")
    private List<TimeSeriesPoint> hydrograph;

    public double getPa() {
        return pa;
    }

    public void setPa(double pa) {
        this.pa = pa;
    }

    public double getpSum() {
        return pSum;
    }

    public void setpSum(double pSum) {
        this.pSum = pSum;
    }

    public double getrSum() {
        return rSum;
    }

    public void setrSum(double rSum) {
        this.rSum = rSum;
    }

    public double getLagHours() {
        return lagHours;
    }

    public void setLagHours(double lagHours) {
        this.lagHours = lagHours;
    }

    public int getDeltaT() {
        return deltaT;
    }

    public void setDeltaT(int deltaT) {
        this.deltaT = deltaT;
    }

    public List<Double> getEffectiveRain() {
        return effectiveRain;
    }

    public void setEffectiveRain(List<Double> effectiveRain) {
        this.effectiveRain = effectiveRain;
    }

    public List<Double> getDischargeRaw() {
        return dischargeRaw;
    }

    public void setDischargeRaw(List<Double> dischargeRaw) {
        this.dischargeRaw = dischargeRaw;
    }

    public List<Double> getDischarge() {
        return discharge;
    }

    public void setDischarge(List<Double> discharge) {
        this.discharge = discharge;
    }

    public double getPeakQ() {
        return peakQ;
    }

    public void setPeakQ(double peakQ) {
        this.peakQ = peakQ;
    }

    public int getPeakIndex() {
        return peakIndex;
    }

    public void setPeakIndex(int peakIndex) {
        this.peakIndex = peakIndex;
    }

    public List<TimeSeriesPoint> getHydrograph() {
        return hydrograph;
    }

    public void setHydrograph(List<TimeSeriesPoint> hydrograph) {
        this.hydrograph = hydrograph;
    }
}
