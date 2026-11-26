package com.bixww.sl.model;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * (StRsvrfcchB)表实体类
 *
 * @author makejava
 * @since 2022-12-27 19:26:01
 */

@Data
public class StRsvrfcchB implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private String stcd;

    private String rsvrtp;

    private BigDecimal damel;

    private BigDecimal ckflz;

    private BigDecimal dsflz;

    private BigDecimal normz;

    private BigDecimal ddz;

    private BigDecimal actz;

    private BigDecimal ttcp;

    private BigDecimal fldcp;

    private BigDecimal actcp;

    private BigDecimal ddcp;

    private BigDecimal hhrz;

    private BigDecimal hmxw;

    private Date hhrztm;

    private BigDecimal hmxinq;

    private BigDecimal rstdr;

    private Date hmxinqtm;

    private BigDecimal hmxotq;

    private Date hmxotqtm;

    private BigDecimal hlrz;

    private Date hlrztm;

    private BigDecimal hmninq;

    private Date hmninqtm;

    private BigDecimal laz;

    private BigDecimal sfq;

    private Date moditime;

}

