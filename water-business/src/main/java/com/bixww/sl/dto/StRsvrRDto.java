package com.bixww.sl.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 每个水库最新实时数据 DTO
 */
public class StRsvrRDto {

    /** 测站编码 */
    private String stcd;

    /** 时间 */
    private Date tm;

    /** 水位（m） */
    private BigDecimal rz;

    /** 库容（m³） */
    private BigDecimal w;

    /** 入库流量（m³/s） */
    private BigDecimal inq;

    /** 出库流量（m³/s） */
    private BigDecimal otq;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public BigDecimal getRz() {
        return rz;
    }

    public void setRz(BigDecimal rz) {
        this.rz = rz;
    }

    public BigDecimal getW() {
        return w;
    }

    public void setW(BigDecimal w) {
        this.w = w;
    }

    public BigDecimal getInq() {
        return inq;
    }

    public void setInq(BigDecimal inq) {
        this.inq = inq;
    }

    public BigDecimal getOtq() {
        return otq;
    }

    public void setOtq(BigDecimal otq) {
        this.otq = otq;
    }
}
