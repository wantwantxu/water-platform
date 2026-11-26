package com.bixww.sl.dto;

import io.swagger.annotations.ApiModelProperty;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 河道水位超标 DTO
 * 对应 SQL: listExceedWarning、listExceedGuarantee
 */
public class RiverStationAlertDto {

    /** 站码 */
    private String stcd;

    /** 站名 */
    private String stnm;

    /** 河流名称 */
    private String rvnm;

    /** 测量时间 */
    private Date tm;

    /** 水位 */
    private BigDecimal z;

    /** 流量 */
    private BigDecimal q;

    /** 警戒水位 */
    @ApiModelProperty("警戒水位")
    private BigDecimal wrz;

    /** 保证水位 */
    @ApiModelProperty("保证水位")
    private BigDecimal grz;

    // Getter & Setter
    public String getStcd() { return stcd; }
    public void setStcd(String stcd) { this.stcd = stcd; }

    public String getStnm() { return stnm; }
    public void setStnm(String stnm) { this.stnm = stnm; }

    public String getRvnm() { return rvnm; }
    public void setRvnm(String rvnm) { this.rvnm = rvnm; }

    public Date getTm() { return tm; }
    public void setTm(Date tm) { this.tm = tm; }

    public BigDecimal getZ() { return z; }
    public void setZ(BigDecimal z) { this.z = z; }

    public BigDecimal getQ() { return q; }
    public void setQ(BigDecimal q) { this.q = q; }

    public BigDecimal getWrz() { return wrz; }
    public void setWrz(BigDecimal wrz) { this.wrz = wrz; }

    public BigDecimal getGrz() { return grz; }
    public void setGrz(BigDecimal grz) { this.grz = grz; }
}
