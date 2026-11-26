package com.bixww.stats.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AreaRainfallDto {
    private String code;
    private String name;
    private BigDecimal rain;
    private Integer stationCount;
}
