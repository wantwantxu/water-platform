package com.bixww.ss.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SsBasinStationRainDto {

    private String stcd;

    private BigDecimal weightValue;

    private BigDecimal stationRain;
}
