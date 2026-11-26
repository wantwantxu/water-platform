package com.bixww.sl.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 水库水情表
 * @author water-platform
 * @date 2021-03-20 10:10:57
 */
public class StRsvrR implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * stcd
    */
    private String stcd;

    /**
    * tm
    */
    private String tm;

    /**
    * 相应时间的库（坝）上水位，计量单位为m。
    */
    private BigDecimal rz;

    /**
    * 汇入水库的流量总和，计量单位为m3/s。
    */
    private BigDecimal inq;

    /**
    * 水库测站所代表的水库蓄水量，计量单位为10^6m3。
    */
    private BigDecimal w;

    /**
    * 相应时间的库（坝）下水位，计量单位为m。
    */
    private BigDecimal blrz;

    /**
    * 单位时间内通过各输水设备下泄的水量之和，计量单位为m3/s。
    */
    private BigDecimal otq;

    /**
    * 库内水位起涨、洪峰等特征信息，rn      河水特征代码rn      干涸1rn      断流2rn      流向不定3rn      逆流4rn      起涨5rn      洪峰6rn      水电厂发电流量p
    */
    private String rwchrcd;

    /**
    * 水库坝前水位的变化趋势rn      水势代码rn      落4rn      涨5rn      平6
    */
    private String rwptn;

    /**
    * 反推入库流量时所采用的时段长度。
    */
    private BigDecimal inqdr;

    /**
    * 水库入库流量的测验方法rn      测流方法代码rn      水位流量关系曲线1rn      浮标及溶液测流法2rn      流速仪及量水建筑物3rn      估算法4rn      adcp5rn      电功率反推法6rn      其它方法9
    */
    private String msqmt;


    public StRsvrR() {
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

    public BigDecimal getRz() {
        return rz;
    }

    public void setRz(BigDecimal rz) {
        this.rz = rz;
    }

    public BigDecimal getInq() {
        return inq;
    }

    public void setInq(BigDecimal inq) {
        this.inq = inq;
    }

    public BigDecimal getW() {
        return w;
    }

    public void setW(BigDecimal w) {
        this.w = w;
    }

    public BigDecimal getBlrz() {
        return blrz;
    }

    public void setBlrz(BigDecimal blrz) {
        this.blrz = blrz;
    }

    public BigDecimal getOtq() {
        return otq;
    }

    public void setOtq(BigDecimal otq) {
        this.otq = otq;
    }

    public String getRwchrcd() {
        return rwchrcd;
    }

    public void setRwchrcd(String rwchrcd) {
        this.rwchrcd = rwchrcd;
    }

    public String getRwptn() {
        return rwptn;
    }

    public void setRwptn(String rwptn) {
        this.rwptn = rwptn;
    }

    public BigDecimal getInqdr() {
        return inqdr;
    }

    public void setInqdr(BigDecimal inqdr) {
        this.inqdr = inqdr;
    }

    public String getMsqmt() {
        return msqmt;
    }

    public void setMsqmt(String msqmt) {
        this.msqmt = msqmt;
    }

}
