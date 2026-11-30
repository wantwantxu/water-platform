package com.bixww.sl.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date tm;

    /** 水位 */
    private BigDecimal z;

    /** 流量 */
    private BigDecimal q;

    /** 断面过水面积 */
    private BigDecimal xsa;

    /** 断面平均流速 */
    private BigDecimal xsavv;

    /** 断面最大流速 */
    private BigDecimal xsmxv;

    /** 河水特征码 */
    private String flwchrcd;

    /** 经度 */
    private Double lgtd;

    /** 纬度 */
    private Double lttd;

    private String stnm;
    private String sttp;
    private String rvnm;
    private String wptn;
    private String msqmt;
    private String msamt;
    private String msvmt;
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

    public BigDecimal getXsa() { return xsa; }
    public void setXsa(BigDecimal xsa) { this.xsa = xsa; }

    public BigDecimal getXsavv() { return xsavv; }
    public void setXsavv(BigDecimal xsavv) { this.xsavv = xsavv; }

    public BigDecimal getXsmxv() { return xsmxv; }
    public void setXsmxv(BigDecimal xsmxv) { this.xsmxv = xsmxv; }

    public String getFlwchrcd() { return flwchrcd; }
    public void setFlwchrcd(String flwchrcd) { this.flwchrcd = flwchrcd; }

    public Double getLgtd() { return lgtd; }
    public void setLgtd(Double lgtd) { this.lgtd = lgtd; }

    public Double getLttd() { return lttd; }
    public void setLttd(Double lttd) { this.lttd = lttd; }

    public String getWptn() { return wptn; }
    public void setWptn(String wptn) { this.wptn = wptn; }

    public String getMsqmt() { return msqmt; }
    public void setMsqmt(String msqmt) { this.msqmt = msqmt; }

    public String getMsamt() { return msamt; }
    public void setMsamt(String msamt) { this.msamt = msamt; }

    public String getMsvmt() { return msvmt; }
    public void setMsvmt(String msvmt) { this.msvmt = msvmt; }
}
