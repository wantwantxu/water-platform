package com.bixww.ss.query;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SsWarnQuery {

    private Long id;
    private String startDate;
    private String endDate;
    private String stationId;
    private String stnm;
    private String damageStatus;
    private String stcd;
    private BigDecimal rtValue;
    private BigDecimal warnValue;
    private String type;
    private String statisType;
}
