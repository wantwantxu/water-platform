package com.bixww.sl.model;

import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 降水量统计表
 * @author water-platform
 * @date 2021-03-20 10:12:18
 */
public class StPstatR implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * stcd
    */
    @TableId
    private String stcd;

    /**
    * idtm
    */
    private Date idtm;

    /**
    * sttdrcd
    */
    private String sttdrcd;

    /**
    * 统计时段内降水量累计值，只存储旬月降水量，日降水量存储于降水量表中，计量单位为mm。
    */
    private BigDecimal accp;


    public StPstatR() {
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public Date getIdtm() {
        return idtm;
    }

    public void setIdtm(Date idtm) {
        this.idtm = idtm;
    }

    public String getSttdrcd() {
        return sttdrcd;
    }

    public void setSttdrcd(String sttdrcd) {
        this.sttdrcd = sttdrcd;
    }

    public BigDecimal getAccp() {
        return accp;
    }

    public void setAccp(BigDecimal accp) {
        this.accp = accp;
    }

}
