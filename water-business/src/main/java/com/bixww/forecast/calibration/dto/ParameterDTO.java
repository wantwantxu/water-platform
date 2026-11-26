package com.bixww.forecast.calibration.dto;

import java.math.BigDecimal;

public class ParameterDTO {

    private String paramName;    // 参数名称，如 K、WM
    private String label;        // 参数中文描述
    private Double initial;      // 推荐值 / 初始值
    private BigDecimal valueMin;          // 最小值
    private BigDecimal valueMax;          // 最大值
    private Double step;         // 步长（可选）
    private Boolean optimize;    // 是否参与优化
    private BigDecimal sort;

    // getter & setter
    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public Double getInitial() { return initial; }
    public void setInitial(Double initial) { this.initial = initial; }

    public BigDecimal getValueMin() {
        return valueMin;
    }

    public void setValueMin(BigDecimal valueMin) {
        this.valueMin = valueMin;
    }

    public BigDecimal getValueMax() {
        return valueMax;
    }

    public void setValueMax(BigDecimal valueMax) {
        this.valueMax = valueMax;
    }

    public Double getStep() { return step; }
    public void setStep(Double step) { this.step = step; }
    public Boolean getOptimize() { return optimize; }
    public void setOptimize(Boolean optimize) { this.optimize = optimize; }

    public BigDecimal getSort() {
        return sort;
    }

    public void setSort(BigDecimal sort) {
        this.sort = sort;
    }
}
