package com.bixww.forecast.waterSurfaceLine.dto;
import lombok.Data;
import java.time.Instant;
@Data
public class DischargePoint {
    private Instant time;
    private double q; // m3/s
}
