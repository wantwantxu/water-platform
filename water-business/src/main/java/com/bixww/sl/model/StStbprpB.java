package com.bixww.sl.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @description 测站基本属性表
 * @author water-platform
 * @date 2021-03-20 09:56:37
 */
public class StStbprpB implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是由全国统一编制的，用于标识涉及报送降水、蒸发、河道、水库、闸坝、泵站、潮汐、沙情、冰情、墒情、地下水、水文预报等信息的各类测站的站码。测站编码具有唯一性，由数字和大写字母组成的8位字符串，按《全国水文测站编码》执行。
     */
    private String stcd;

    /**
     * 测站编码所代表测站的中文名称。
     */
    private String stnm;

    /**
     * 测站所属河流的中文名称。
     */
    private String rvnm;

    /**
     * 测站所属水系的中文名称。
     */
    private String hnnm;

    /**
     * 测站所属流域的中文名称。
     */
    private String bsnm;

    /**
     * 测站所属流域的编码（ABAC basin_code 属性对应列）。
     */
    private String bscd;

    /**
     * 测站代表点所在地理位置的东经度，单位为度，保留6位小数。
     */
    private Double lgtd;

    /**
     * 测站代表点所在地理位置的北纬度，单位为度，保留6位小数。
     */
    private Double lttd;

    /**
     * 测站代表点所在地县级以下详细地址。
     */
    private String stlc;

    /**
     * 测站代表点所在地的行政区划代码。行政区划代码编码按gb /t 2260执行。
     */
    private String addvcd;

    /**
     * 测站观测水位时所采用的基面高程系的名称。除特别注明以外，本数据表中存储的关于某一测站的所有高程、水位数值均是相对于该测站基面的。
     */
    private String dtmnm;

    /**
     * 测站观测水位时所采用基面高程系的基准面与该水文站所在流域的基准高程系基准面的高差，计量单位为m。
     */
    private BigDecimal dtmel;

    /**
     * 测站基于基面高程的水位值，遇水位断面沉降等因素影响需要设置基面修正值来修正水位为基面高程，计量单位为m。
     */
    private BigDecimal dtpr;

    /**
     * 标识测站类型的两位字母代码。测站类型代码由两位大写英文字母组成，第一位固定不变，表示大的测站类型，第二位根据情况可以扩展，表示大的测站类型的细分，如果没有细分的情况下，重复第一位。大的测站类型目前分为8种。rn      类型    代码rn      气象站    mmrn      蒸发站    bbrn      堰闸水文站   ddrn      潮位站    ttrn      泵站    dprn      墒情站    ssrn      雨量站    pprn      河道水文站   zqrn      河道水位站   zzrn      水库水文站   rrrn      地下水站    zgrn      分洪水位站   zb
     */
    private String sttp;

    /**
     * 描述测站报汛的级别rn      报汛等级含义rn      1中央报汛站rn      2省级重点报汛站rn      3省级一般报汛站rn      4其它报汛站rn      5山洪报汛站
     */
    private String frgrd;

    /**
     * 测站完成建站的时间。编码格式为： yyyymm。rn      其中：rn      yyyy 为四位数字，表示年份；rn      mm为二位数字，表示月份，若数值不足两位，前面加0补齐。
     */
    private String esstym;

    /**
     * 测站建站后开始报汛的时间。rn      其中：rn      yyyy 为四位数字，表示年份；rn      mm为二位数字，表示月份，若数值不足两位，前面加0补齐。
     */
    private String bgfrym;

    /**
     * 测站所隶属的行业管理单位。
     */
    private String atcunit;

    /**
     * 测站信息报送质量责任单位，依据水利部水文局下发的文件《全国水情信息报送质量管理规定》（水文情〔2008〕5号），承担信息报送管理责任。
     */
    private String admauth;

    /**
     * 测站信息交换管理单位。
     */
    private String locality;

    /**
     * 描述测站站房位于河流的左岸或右岸的代码，取“0”表示观测站房位于河流的左岸，取“1”表示测站站房位于河流的右岸，若测站并不在河流上，则置为空值。
     */
    private String stbk;

    /**
     * 测站岸边面向测验断面所处的方位，单位为(°)
     */
    private Integer stazt;

    /**
     * 自测站基本水尺断面至该河直接汇入的河、库、湖、海汇合口的河流长度，灌渠或无尾河取空值，单位为km，计至一位小数。
     */
    private BigDecimal dstrvm;

    /**
     * 测站上游由该站控制的流域面积，单位为km2，计至整数位。
     */
    private Integer drna;

    /**
     * 用于快速输入测站名称的编码，采用测站名称的汉语拼音首字母构成，不区分大小写。
     */
    private String phcd;

    /**
     * 启用标志取值“0”和“1”。当取值为“1”时，代表启用该站报汛；当测站报汛出现异常情况无法马上排除时，启用标识应设为“0”，停止该站报汛，默认值为“1”。
     */
    private String usfl;

    /**
     * s varchar(200)
     */
    private String comments;

    /**
     * 用于保存该条记录的最新插入或者修改时间，取系统日期时间，精确到秒。
     */
    private Date moditime;


    public StStbprpB() {
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }
    public String getStnm() {
        return stnm == null ? null : stnm.trim();
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getRvnm() {
        return rvnm == null ? null : rvnm.trim();
    }

    public void setRvnm(String rvnm) {
        this.rvnm = rvnm;
    }

    public String getHnnm() {
        return hnnm == null ? null : hnnm.trim();
    }

    public void setHnnm(String hnnm) {
        this.hnnm = hnnm;
    }

    public String getBsnm() {
        return bsnm == null ? null : bsnm.trim();
    }

    public void setBsnm(String bsnm) {
        this.bsnm = bsnm;
    }

    public String getBscd() {
        return bscd == null ? null : bscd.trim();
    }

    public void setBscd(String bscd) {
        this.bscd = bscd;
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

    public String getStlc() {
        return stlc == null ? null : stlc.trim();
    }

    public void setStlc(String stlc) {
        this.stlc = stlc;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public String getDtmnm() {
        return dtmnm;
    }

    public void setDtmnm(String dtmnm) {
        this.dtmnm = dtmnm;
    }

    public BigDecimal getDtmel() {
        return dtmel;
    }

    public void setDtmel(BigDecimal dtmel) {
        this.dtmel = dtmel;
    }

    public BigDecimal getDtpr() {
        return dtpr;
    }

    public void setDtpr(BigDecimal dtpr) {
        this.dtpr = dtpr;
    }

    public String getSttp() {
        return sttp;
    }

    public void setSttp(String sttp) {
        this.sttp = sttp;
    }

    public String getFrgrd() {
        return frgrd;
    }

    public void setFrgrd(String frgrd) {
        this.frgrd = frgrd;
    }

    public String getEsstym() {
        return esstym;
    }

    public void setEsstym(String esstym) {
        this.esstym = esstym;
    }

    public String getBgfrym() {
        return bgfrym;
    }

    public void setBgfrym(String bgfrym) {
        this.bgfrym = bgfrym;
    }

    public String getAtcunit() {
        return atcunit;
    }

    public void setAtcunit(String atcunit) {
        this.atcunit = atcunit;
    }

    public String getAdmauth() {
        return admauth;
    }

    public void setAdmauth(String admauth) {
        this.admauth = admauth;
    }

    public String getLocality() {
        return locality;
    }

    public void setLocality(String locality) {
        this.locality = locality;
    }

    public String getStbk() {
        return stbk;
    }

    public void setStbk(String stbk) {
        this.stbk = stbk;
    }

    public Integer getStazt() {
        return stazt;
    }

    public void setStazt(Integer stazt) {
        this.stazt = stazt;
    }

    public BigDecimal getDstrvm() {
        return dstrvm;
    }

    public void setDstrvm(BigDecimal dstrvm) {
        this.dstrvm = dstrvm;
    }

    public Integer getDrna() {
        return drna;
    }

    public void setDrna(Integer drna) {
        this.drna = drna;
    }

    public String getPhcd() {
        return phcd;
    }

    public void setPhcd(String phcd) {
        this.phcd = phcd;
    }

    public String getUsfl() {
        return usfl;
    }

    public void setUsfl(String usfl) {
        this.usfl = usfl;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Date getModitime() {
        return moditime;
    }

    public void setModitime(Date moditime) {
        this.moditime = moditime;
    }

}
