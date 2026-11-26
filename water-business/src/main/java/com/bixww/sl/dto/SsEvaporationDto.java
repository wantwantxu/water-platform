package com.bixww.sl.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 功能描述:
 *
 * @Author: 王辉
 * @Date: 2024-05-29 14:40
 */
public class SsEvaporationDto {

    private String stcd;

    private String stnm;

    private Date tm;

    private String eptp;

    private BigDecimal value;

    private Double lgtd;

    private Double lttd;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public String getEptp() {
        return eptp;
    }

    public void setEptp(String eptp) {
        this.eptp = eptp;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public Double getLgtd() {
        return lgtd;
    }

    public void setLgtd(Double lgtd) {
        this.lgtd = lgtd;
    }

    public Double getLttd() {
        return lttd;
    }

    public void setLttd(Double lttd) {
        this.lttd = lttd;
    }
}
