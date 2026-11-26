package com.bixww.ss.dto;

import lombok.Data;

import java.util.Date;
@Data
public class SsWarnDamageDto {

    private long id;
    private String stationId;
    private Date tm;
    private Double rtValue;
    private Double warnValue;
    private String type;
    private String statisType;
    private String status;
    private String stnm;
    private String damageStatus;
}
