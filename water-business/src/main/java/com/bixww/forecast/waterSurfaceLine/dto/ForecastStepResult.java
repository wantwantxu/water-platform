package com.bixww.forecast.waterSurfaceLine.dto;
import com.bixww.forecast.waterSurfaceLine.model.WaterSurfaceLine;
import lombok.Data;
import java.time.Instant;
import java.util.List;
@Data
public class ForecastStepResult {
    private Instant time;
    private double q;
    private List<WaterSurfaceLine> waterSurface; // 每个断面 chainage + waterLevel
}