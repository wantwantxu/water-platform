package com.bixww.forecast.singleforecast.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class CalibrationRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String modelKey;
    private String stcd;
    private String upstreamStcd;
    private String calibrationStart;
    private String calibrationEnd;
    private String validationStart;
    private String validationEnd;
    private Double area;
    private Integer populationSize;
    private Integer generations;
    private Long seed;
    private Map<String, Double> params;
    private Map<String, double[]> parameterBounds;
}
