package com.bixww.sl.dto;

import java.util.Date;

/**
 * @description 站点最新降雨记录 DTO
 * 用于查询 st_pptn_r 与 st_stbprp_b 联查后的最新雨量数据
 * 特别说明：必须包含 SQL 中出现的所有字段，否则 MyBatis 自动映射会报错
 */
public class StPptnRDto {

    /** 站码 */
    private String stcd;

    /** 站名 */
    private String stnm;

    /** 时间（从数据库读取为 datetime/timestamp 类型） */
    private Date tm;

    /** 时段/累计雨量（与库字段 drp 一致，前端统一读 drp） */
    private Double drp;

    /** 日雨量（如果 SQL 没有查询可为 null） */
    private Double dyp;

    /** 天气状况代码 */
    private String wth;

    /** 时段长度（分钟或小时） */
    private Double intv;

    /** 实际降雨历时（小时） */
    private Double pdr;

    /** 河名 */
    private String rvnm;

    /** 站点所在地 */
    private String stlc;

    /** 站点类型（如 Z、PP 等） */
    private String sttp;

    /** 经度 */
    private Double lgtd;

    /** 纬度 */
    private Double lttd;

    public StPptnRDto() {}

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

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public Double getDrp() {
        return drp;
    }

    public void setDrp(Double drp) {
        this.drp = drp;
    }

    public Double getDyp() {
        return dyp;
    }

    public void setDyp(Double dyp) {
        this.dyp = dyp;
    }

    public String getWth() {
        return wth;
    }

    public void setWth(String wth) {
        this.wth = wth;
    }

    public Double getIntv() {
        return intv;
    }

    public void setIntv(Double intv) {
        this.intv = intv;
    }

    public Double getPdr() {
        return pdr;
    }

    public void setPdr(Double pdr) {
        this.pdr = pdr;
    }

    public String getRvnm() {
        return rvnm;
    }

    public void setRvnm(String rvnm) {
        this.rvnm = rvnm;
    }

    public String getStlc() {
        return stlc;
    }

    public void setStlc(String stlc) {
        this.stlc = stlc;
    }

    public String getSttp() {
        return sttp;
    }

    public void setSttp(String sttp) {
        this.sttp = sttp;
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
}
