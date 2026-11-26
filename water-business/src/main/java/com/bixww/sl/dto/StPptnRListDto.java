package com.bixww.sl.dto;

import lombok.Data;

import java.util.Date;

@Data
public class StPptnRListDto {
    private String stcd;
    private String stnm;
    private String rvnm;
    private String hnmm;
    private String stlc;
    private String sttp;
    private Double drp;
    private Double intv;
    private Date tm;
}
