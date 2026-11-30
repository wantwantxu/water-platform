package com.bixww.weixin.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class RiverDto {
    private String stcd;
    private String stnm;
    private String rvnm;
    private String sttp;
    private Date tm;
    private BigDecimal z;
    private BigDecimal q;
    private Double lgtd;
    private Double lttd;
    private Double grz;
    private Double grq;
}
