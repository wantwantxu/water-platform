package com.bixww.sl.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 河道防洪指标
 * @author water-platform
 * @date 2021-07-18
 */
public class StRvfcchBDto {

    private String stnm;

    private String stcd;

    /**
     * 左堤高程
     */
    private BigDecimal ldkel;

    /**
     * 右堤高程
     */
    private BigDecimal rdkel;

    /**
     * 警戒水位
     */
    private BigDecimal wrz;

    /**
     * 警戒流量
     */
    private BigDecimal wrq;

    /**
     * 保证水位
     */
    private BigDecimal grz;

    /**
     * 保证流量
     */
    private BigDecimal grq;

    /**
     * 平滩流量
     */
    private BigDecimal flpq;

    /**
     * 实测最高水位
     */
    private BigDecimal obhtz;

    /**
     * 实测最高水位发生时间
     */
    private Date obhtztm;

    /**
     * 调查最高水位
     */
    private BigDecimal ivhz;

    /**
     * 调查最高水位发生时间
     */
    private Date ivhztm;

    /**
     * 实测最大流量
     */
    private BigDecimal obmxq;

    /**
     * 实测最大流量发生时间
     */
    private Date obmxqtm;

    /**
     * 调查最大流量
     */
    private BigDecimal ivmxq;

    /**
     * 调查最大流量发生时间
     */
    private Date ivmxqtm;

    /**
     * 历史最大含沙量
     */
    private BigDecimal hmxs;

    /**
     * 历史最大含沙量出现时间
     */
    private Date hmxstm;

    /**
     * 历史最大断面平均流速
     */
    private BigDecimal hmxavv;

    /**
     * 历史最大断面平均流速出现时间
     */
    private Date hmxavvtm;

    /**
     * 历史最低水位
     */
    private BigDecimal hlz;

    /**
     * 历史最低水位出现时间
     */
    private Date hlztm;

    /**
     * 历史最小流量
     */
    private BigDecimal hmnq;

    /**
     * 历史最小流量出现时间
     */
    private Date hmnqtm;

    /**
     * 高水位告警值
     */
    private BigDecimal taz;

    /**
     * 大流量告警值
     */
    private BigDecimal taq;

    /**
     * 低水位告警值
     */
    private BigDecimal laz;

    /**
     * 小流量告警值
     */
    private BigDecimal laq;

    /**
     * 启动预报水位标准
     */
    private BigDecimal sfz;

    /**
     * 启动预报流量标准
     */
    private BigDecimal sfq;

    /**
     * 时间戳
     */
    private Date moditime;


    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public BigDecimal getLdkel() {
        return ldkel;
    }

    public void setLdkel(BigDecimal ldkel) {
        this.ldkel = ldkel;
    }

    public BigDecimal getRdkel() {
        return rdkel;
    }

    public void setRdkel(BigDecimal rdkel) {
        this.rdkel = rdkel;
    }

    public BigDecimal getWrz() {
        return wrz;
    }

    public void setWrz(BigDecimal wrz) {
        this.wrz = wrz;
    }

    public BigDecimal getWrq() {
        return wrq;
    }

    public void setWrq(BigDecimal wrq) {
        this.wrq = wrq;
    }

    public BigDecimal getGrz() {
        return grz;
    }

    public void setGrz(BigDecimal grz) {
        this.grz = grz;
    }

    public BigDecimal getGrq() {
        return grq;
    }

    public void setGrq(BigDecimal grq) {
        this.grq = grq;
    }

    public BigDecimal getFlpq() {
        return flpq;
    }

    public void setFlpq(BigDecimal flpq) {
        this.flpq = flpq;
    }

    public BigDecimal getObhtz() {
        return obhtz;
    }

    public void setObhtz(BigDecimal obhtz) {
        this.obhtz = obhtz;
    }

    public Date getObhtztm() {
        return obhtztm;
    }

    public void setObhtztm(Date obhtztm) {
        this.obhtztm = obhtztm;
    }

    public BigDecimal getIvhz() {
        return ivhz;
    }

    public void setIvhz(BigDecimal ivhz) {
        this.ivhz = ivhz;
    }

    public Date getIvhztm() {
        return ivhztm;
    }

    public void setIvhztm(Date ivhztm) {
        this.ivhztm = ivhztm;
    }

    public BigDecimal getObmxq() {
        return obmxq;
    }

    public void setObmxq(BigDecimal obmxq) {
        this.obmxq = obmxq;
    }

    public Date getObmxqtm() {
        return obmxqtm;
    }

    public void setObmxqtm(Date obmxqtm) {
        this.obmxqtm = obmxqtm;
    }

    public BigDecimal getIvmxq() {
        return ivmxq;
    }

    public void setIvmxq(BigDecimal ivmxq) {
        this.ivmxq = ivmxq;
    }

    public Date getIvmxqtm() {
        return ivmxqtm;
    }

    public void setIvmxqtm(Date ivmxqtm) {
        this.ivmxqtm = ivmxqtm;
    }

    public BigDecimal getHmxs() {
        return hmxs;
    }

    public void setHmxs(BigDecimal hmxs) {
        this.hmxs = hmxs;
    }

    public Date getHmxstm() {
        return hmxstm;
    }

    public void setHmxstm(Date hmxstm) {
        this.hmxstm = hmxstm;
    }

    public BigDecimal getHmxavv() {
        return hmxavv;
    }

    public void setHmxavv(BigDecimal hmxavv) {
        this.hmxavv = hmxavv;
    }

    public Date getHmxavvtm() {
        return hmxavvtm;
    }

    public void setHmxavvtm(Date hmxavvtm) {
        this.hmxavvtm = hmxavvtm;
    }

    public BigDecimal getHlz() {
        return hlz;
    }

    public void setHlz(BigDecimal hlz) {
        this.hlz = hlz;
    }

    public Date getHlztm() {
        return hlztm;
    }

    public void setHlztm(Date hlztm) {
        this.hlztm = hlztm;
    }

    public BigDecimal getHmnq() {
        return hmnq;
    }

    public void setHmnq(BigDecimal hmnq) {
        this.hmnq = hmnq;
    }

    public Date getHmnqtm() {
        return hmnqtm;
    }

    public void setHmnqtm(Date hmnqtm) {
        this.hmnqtm = hmnqtm;
    }

    public BigDecimal getTaz() {
        return taz;
    }

    public void setTaz(BigDecimal taz) {
        this.taz = taz;
    }

    public BigDecimal getTaq() {
        return taq;
    }

    public void setTaq(BigDecimal taq) {
        this.taq = taq;
    }

    public BigDecimal getLaz() {
        return laz;
    }

    public void setLaz(BigDecimal laz) {
        this.laz = laz;
    }

    public BigDecimal getLaq() {
        return laq;
    }

    public void setLaq(BigDecimal laq) {
        this.laq = laq;
    }

    public BigDecimal getSfz() {
        return sfz;
    }

    public void setSfz(BigDecimal sfz) {
        this.sfz = sfz;
    }

    public BigDecimal getSfq() {
        return sfq;
    }

    public void setSfq(BigDecimal sfq) {
        this.sfq = sfq;
    }

    public Date getModitime() {
        return moditime;
    }

    public void setModitime(Date moditime) {
        this.moditime = moditime;
    }
}
