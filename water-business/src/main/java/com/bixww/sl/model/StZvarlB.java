package com.bixww.sl.model;

import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * (StZvarlB)表实体类
 *
 * @author makejava
 * @since 2022-12-28 14:26:30
 */

public class StZvarlB implements Serializable {

    private static final long serialVersionUID = 1L;
    @TableId
    private String stcd;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date mstm;
    
    private BigDecimal ptno;
    
    private BigDecimal rz;
    
    private BigDecimal w;
    
    private BigDecimal wsfa;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date moditime;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public Date getMstm() {
        return mstm;
    }

    public void setMstm(Date mstm) {
        this.mstm = mstm;
    }

    public BigDecimal getPtno() {
        return ptno;
    }

    public void setPtno(BigDecimal ptno) {
        this.ptno = ptno;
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

    public BigDecimal getWsfa() {
        return wsfa;
    }

    public void setWsfa(BigDecimal wsfa) {
        this.wsfa = wsfa;
    }

    public Date getModitime() {
        return moditime;
    }

    public void setModitime(Date moditime) {
        this.moditime = moditime;
    }
}


