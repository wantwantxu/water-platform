package com.bixww.sl.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 河道水情 DTO
 * 对应 SQL: getLatestByStation、listLatest、listByWindow
 */
public class StRiverRDto {

    /** 站码 */
    private String stcd;

    /** 测量时间 */
    private Date tm;

    /** 水位 */
    private BigDecimal z;

    /** 流量 */
    private BigDecimal q;

    /** 经度 */
    private Double lgtd;

    /** 纬度 */
    private Double lttd;

    private String stnm;
    private String sttp;
    private String rvnm;
    private String wptn;
    private BigDecimal wrz;
    private BigDecimal grz;
    /** 0 无数据，1 蓝正常，2 黄接近，3 橙超警，4 红超保 */
    private Integer alarmLevel;
    private String alarmName;

    // Getter & Setter
    public String getStcd() { return stcd; }
    public void setStcd(String stcd) { this.stcd = stcd; }

    public Date getTm() { return tm; }
    public void setTm(Date tm) { this.tm = tm; }

    public BigDecimal getZ() { return z; }
    public void setZ(BigDecimal z) { this.z = z; }

    public BigDecimal getQ() { return q; }
    public void setQ(BigDecimal q) { this.q = q; }

    public Double getLgtd() { return lgtd; }
    public void setLgtd(Double lgtd) { this.lgtd = lgtd; }

    public Double getLttd() { return lttd; }
    public void setLttd(Double lttd) { this.lttd = lttd; }
}
