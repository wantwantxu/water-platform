package com.bixww.forecast.singleforecast.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class SingleStationForecastRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String modelKey;
    private String stcd;
    private String startTime;
    private Double area;
    private Double baseFlow;
    private Double warnQ;
    private Double guarQ;
    private List<Double> rainfall;
    private List<Double> evaporation;
    private Map<String, Double> params;
    private Long scenarioId;
    private String upstreamStcd;
    private Long calibrationId;
    private String runType;
    private List<Double> upstreamFlow;
}
