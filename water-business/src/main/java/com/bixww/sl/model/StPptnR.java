package com.bixww.sl.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 降水量表
 * @author water-platform
 * @date 2021-03-20 10:08:11
 */
public class StPptnR implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * stcd
    */
    private String stcd;

    /**
    * 降水量值的截止时间。
    */
    private String tm;

    /**
    * 表示指定时段内的降水量，计量单位为mm。
    */
    private BigDecimal drp;

    /**
    * 描述测站所报时段降水量的统计时段长度，计量单位为h。
    */
    private BigDecimal intv;

    /**
    * 描述指定时段的实际降雨时间。数据存储的格式是hh.nn，其中hh为小时数，取值为00～23；nn为分钟数，取值为01～59。当降水历时为整小时数时，可只列小时数。
    */
    private BigDecimal pdr;

    /**
    * 表示前一天8时至截至8时共计24h的累计降水量，计量单位为mm。
    */
    private BigDecimal dyp;

    /**
    * 时间字段截至时刻的天气状况，用代码表示。rn      天气状况代码rn      雪5rn      雨夹雪6rn      雨7rn      阴8rn      晴9
    */
    private String wth;


    public StPptnR() {
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public BigDecimal getDrp() {
        return drp;
    }

    public void setDrp(BigDecimal drp) {
        this.drp = drp;
    }

    public BigDecimal getIntv() {
        return intv;
    }

    public void setIntv(BigDecimal intv) {
        this.intv = intv;
    }

    public BigDecimal getPdr() {
        return pdr;
    }

    public void setPdr(BigDecimal pdr) {
        this.pdr = pdr;
    }

    public BigDecimal getDyp() {
        return dyp;
    }

    public void setDyp(BigDecimal dyp) {
        this.dyp = dyp;
    }

    public String getWth() {
        return wth;
    }

    public void setWth(String wth) {
        this.wth = wth;
    }

}
