package com.bixww.forecast.eval.dto;

public class EvaluationResult {
    private double rmse;
    private double bias;
    private double relError;
    private double nse;

    public EvaluationResult(double rmse, double bias, double relError, double nse) {
        this.rmse = rmse;
        this.bias = bias;
        this.relError = relError;
        this.nse = nse;
    }

    public double getRmse() {
        return rmse;
    }

    public double getBias() {
        return bias;
    }

    public double getRelError() {
        return relError;
    }

    public double getNse() {
        return nse;
    }

    @Override
    public String toString() {
        return String.format("RMSE=%.3f, Bias=%.3f, RE=%.3f, NSE=%.3f", rmse, bias, relError, nse);
    }
}