package com.bixww.forecast.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "时间序列数据点")
public class TimeSeriesPoint {
    @Schema(description ="时间点")
    private LocalDateTime time;

    @Schema(description ="数值", example = "150.5")
    private Double value;

    public TimeSeriesPoint(LocalDateTime time, Double value) {
        this.time = time;
        this.value = value;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }
}
