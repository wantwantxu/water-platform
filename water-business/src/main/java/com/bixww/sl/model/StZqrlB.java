package com.bixww.sl.model;

import com.baomidou.mybatisplus.annotation.TableId;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * (StZqrlB)表实体类
 *
 * @author makejava
 * @since 2022-12-28 11:31:16
 */
public class StZqrlB {
    @TableId
    private String stcd;

    private String lnnm;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date bgtm;

    /** 点序号（表列 numeric，实体类型与列一致，避免 JDBC 参数类型不匹配导致插入失败） */
    private BigDecimal ptno;

    /** 水位 */
    private BigDecimal z;

    /** 流量 */
    private BigDecimal q;

    private String comments;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date moditime;


    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getLnnm() {
        return lnnm;
    }

    public void setLnnm(String lnnm) {
        this.lnnm = lnnm;
    }

    public Date getBgtm() {
        return bgtm;
    }

    public void setBgtm(Date bgtm) {
        this.bgtm = bgtm;
    }

    public BigDecimal getPtno() {
        return ptno;
    }

    public void setPtno(BigDecimal ptno) {
        this.ptno = ptno;
    }

    public BigDecimal getZ() {
        return z;
    }

    public void setZ(BigDecimal z) {
        this.z = z;
    }

    public BigDecimal getQ() {
        return q;
    }

    public void setQ(BigDecimal q) {
        this.q = q;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Date getModitime() {
        return moditime;
    }

    public void setModitime(Date moditime) {
        this.moditime = moditime;
    }

    }
