package com.bixww.sl.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 土壤墒情表
 * @author water-platform
 */
public class StSoilRDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String stcd;
    private String stnm;
    private Double lgtd;
    private Double lttd;
    private Date tm;
    //扩展关键字
    private String exkey;
    //垂线平均含水量
    private BigDecimal vtavslm;
    //表层含水量
    private BigDecimal srlslm;
    //10cm深度含水量
    private BigDecimal slm10;
    //20cm深度含水量
    private BigDecimal slm20;
    //30cm深度含水量
    private BigDecimal slm30;
    //40cm深度含水量
    private BigDecimal slm40;
    //60cm深度含水量
    private BigDecimal slm60;
    //80cm深度含水量
    private BigDecimal slm80;
    //100cm深度含水量
    private BigDecimal slm100;
    //作物种类
    private String crpty;
    //作物生长期
    private String crpgrwprd;
    //作物水分状态
    private String hitrsn;
    //土壤含水量测法
    private String slmmmt;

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

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public String getExkey() {
        return exkey;
    }

    public void setExkey(String exkey) {
        this.exkey = exkey;
    }

    public BigDecimal getVtavslm() {
        return vtavslm;
    }

    public void setVtavslm(BigDecimal vtavslm) {
        this.vtavslm = vtavslm;
    }

    public BigDecimal getSrlslm() {
        return srlslm;
    }

    public void setSrlslm(BigDecimal srlslm) {
        this.srlslm = srlslm;
    }

    public BigDecimal getSlm10() {
        return slm10;
    }

    public void setSlm10(BigDecimal slm10) {
        this.slm10 = slm10;
    }

    public BigDecimal getSlm20() {
        return slm20;
    }

    public void setSlm20(BigDecimal slm20) {
        this.slm20 = slm20;
    }

    public BigDecimal getSlm30() {
        return slm30;
    }

    public void setSlm30(BigDecimal slm30) {
        this.slm30 = slm30;
    }

    public BigDecimal getSlm40() {
        return slm40;
    }

    public void setSlm40(BigDecimal slm40) {
        this.slm40 = slm40;
    }

    public BigDecimal getSlm60() {
        return slm60;
    }

    public void setSlm60(BigDecimal slm60) {
        this.slm60 = slm60;
    }

    public BigDecimal getSlm80() {
        return slm80;
    }

    public void setSlm80(BigDecimal slm80) {
        this.slm80 = slm80;
    }

    public BigDecimal getSlm100() {
        return slm100;
    }

    public void setSlm100(BigDecimal slm100) {
        this.slm100 = slm100;
    }

    public String getCrpty() {
        return crpty;
    }

    public void setCrpty(String crpty) {
        this.crpty = crpty;
    }

    public String getCrpgrwprd() {
        return crpgrwprd;
    }

    public void setCrpgrwprd(String crpgrwprd) {
        this.crpgrwprd = crpgrwprd;
    }

    public String getHitrsn() {
        return hitrsn;
    }

    public void setHitrsn(String hitrsn) {
        this.hitrsn = hitrsn;
    }

    public String getSlmmmt() {
        return slmmmt;
    }

    public void setSlmmmt(String slmmmt) {
        this.slmmmt = slmmmt;
    }
}
