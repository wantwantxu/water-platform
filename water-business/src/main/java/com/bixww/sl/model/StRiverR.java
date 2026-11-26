package com.bixww.sl.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 河道水情表
 * @author water-platform
 * @date 2021-03-20 10:10:08
 */
public class StRiverR implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * stcd
    */
    private String stcd;

    /**
    * 水情发生的时间。
    */
    private String tm;

    /**
    * 测站断面相应时间的水位，计量单位为m。
    */
    private BigDecimal z;

    /**
    * 测站测验断面相应时间通过的流量，计量单位为m3/s。
    */
    private BigDecimal q;

    /**
    * 流量通过时相应的过流面积，计量单位为m2，计至三位小数。
    */
    private BigDecimal xsa;

    /**
    * 给定时间河道水文站实测流量时所测得的测验断面平均流速， 计量单位为m/s。
    */
    private BigDecimal xsavv;

    /**
    * 给定时间河道水文站实测流量时所测得的测验断面最大点流速， 计量单位为m/s。
    */
    private BigDecimal xsmxv;

    /**
    * 给定时间河道洪水起涨、流向、干枯、断流和峰值等特征的描述代码，河水特征及其代码应按表37确定。rn      河水特征代码rn      干涸1rn      断流2rn      流向不定3rn      逆流4rn      起涨5rn      洪峰6rn      水电厂发电流量p
    */
    private String flwchrcd;

    /**
    * 河道洪水水位的涨落信息，水势及其代码应按表38确定。rn      水势代码rn      落4rn      涨5rn      平6
    */
    private String wptn;

    /**
    * 流量的施测方法，测流方法及其代码应按表39确定。rn      测流方法代码rn      水位流量关系曲线1rn      浮标及溶液测流法2rn      流速仪及量水建筑物3rn      估算法4rn      adcp5rn      电功率反推法6rn      其它方法9
    */
    private String msqmt;

    /**
    * 过流断面面积的测量方法，测积方法及其代码应按表40确定。rn      测积方法代码rn      水位面积关系曲线1rn      测深杆或测深锤、铅鱼2rn      回声测深仪3rn      adcp5rn      其它方法9
    */
    private String msamt;

    /**
    * 水流速度的测量方法，测速方法及其代码应按表41确定。rn      测速方法代码rn      流速仪1rn      浮标法2rn      声学法3rn      adcp5rn      其它方法9
    */
    private String msvmt;


    public StRiverR() {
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

    public BigDecimal getXsa() {
        return xsa;
    }

    public void setXsa(BigDecimal xsa) {
        this.xsa = xsa;
    }

    public BigDecimal getXsavv() {
        return xsavv;
    }

    public void setXsavv(BigDecimal xsavv) {
        this.xsavv = xsavv;
    }

    public BigDecimal getXsmxv() {
        return xsmxv;
    }

    public void setXsmxv(BigDecimal xsmxv) {
        this.xsmxv = xsmxv;
    }

    public String getFlwchrcd() {
        return flwchrcd;
    }

    public void setFlwchrcd(String flwchrcd) {
        this.flwchrcd = flwchrcd;
    }

    public String getWptn() {
        return wptn;
    }

    public void setWptn(String wptn) {
        this.wptn = wptn;
    }

    public String getMsqmt() {
        return msqmt;
    }

    public void setMsqmt(String msqmt) {
        this.msqmt = msqmt;
    }

    public String getMsamt() {
        return msamt;
    }

    public void setMsamt(String msamt) {
        this.msamt = msamt;
    }

    public String getMsvmt() {
        return msvmt;
    }

    public void setMsvmt(String msvmt) {
        this.msvmt = msvmt;
    }

}
