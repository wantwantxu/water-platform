package com.bixww.forecast.objects.dto;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "模型输入数据DTO")
public class ModelInput {
    @Schema(description ="面雨量时序数据", name = "面雨量时序")
    private double[] rainfall;    // 面雨量时序

    @Schema(description ="蒸发时序数据", name = "蒸发时序")
    private double[] evaporation; // 蒸发时序（默认0）

    public ModelInput(double[] rainfall, double[] evaporation) {
        this.rainfall = rainfall;
        this.evaporation = evaporation;
    }

    public double[] getRainfall() {
        return rainfall;
    }

    public void setRainfall(double[] rainfall) {
        this.rainfall = rainfall;
    }

    public double[] getEvaporation() {
        return evaporation;
    }

    public void setEvaporation(double[] evaporation) {
        this.evaporation = evaporation;
    }
}
