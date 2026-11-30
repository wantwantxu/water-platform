package com.bixww.forecast.singleforecast.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RainfallScenarioRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String stcd;
    private String scenarioName;
    private String startTime;
    private Integer hours;
    private Long seed;
    private Double peakRainfall;
    private Double totalRainfall;
}
