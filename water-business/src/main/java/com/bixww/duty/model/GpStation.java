package com.bixww.duty.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 电站基本信息
 */
public class GpStation {

    // 主键ID
    private String gpId;

    // 站码
    private String gpZhanma;

    // 水文编码
    private String gpSwcode;

    // 站点名称
    private String gpName;

    // 站点名称简拼
    private String gpNamejp;

    // 站点类型
    private String gpType;

    // 校核水位修正值
    private BigDecimal gpXyswrevise;

    // 警戒水位修正值
    private BigDecimal gpWswrevise;

    // 水位修正值
    private BigDecimal gpSwrevise;

    // 库容率
    private String gpKuronglv;

    // 所属省份ID
    private String fProvinceid;

    // 所属城市ID
    private String fCityid;

    // 所属区县ID
    private String fCountyid;

    // 正常水位
    private BigDecimal gpZshuiwei;

    // 正常库容
    private BigDecimal gpZkurong;

    // 设计水位
    private BigDecimal gpSshuiwei;

    // 设计库容
    private BigDecimal gpSkurong;

    // 校核水位
    private BigDecimal gpBshuiwei;

    // 总库容
    private BigDecimal gpRongliang;

    // 汛限水位
    private BigDecimal gpWshuiwei;

    // 出流系数
    private BigDecimal gpClxishu;

    // 负责单位
    private String gpFuzhedw;

    // 联系电话
    private String gpFuzhedh;

    // 联系人
    private String gpLianxirren;

    // 水位阈值
    private BigDecimal gpSwfazhi;

    // 流量阈值
    private BigDecimal gpClfazhi;

    // 闸门阈值
    private BigDecimal gpZmfazhi;

    // 删除标记(0:未删除 1:已删除)
    private Integer fDeletemark;

    // 启用标记(0:禁用 1:启用)
    private Integer fEnabledmark;

    // 描述信息
    private String fDescription;

    // 创建时间
    private Date fCreatedate;

    // 创建人ID
    private String fCreateuserid;

    // 创建人姓名
    private String fCreateusername;

    // 修改时间
    private Date fModifydate;

    // 修改人ID
    private String fModifyuserid;

    // 修改人姓名
    private String fModifyusername;

    // 管理单位
    private String gpGldanweri;

    // 管理单位联系人
    private String gpGldwlxr;

    // 管理单位联系电话
    private String gpGldwlxdh;

    // 预警时间(分钟)
    private Integer gpYujinsj;

    // 地质类型
    private String gpDztype;

    // 排序字段
    private Double gpSort;

    // 经度
    private Double gpLog;

    // 纬度
    private Double gpLat;

    // 备注信息
    private String gpRemarks;

    // 处理单位
    private String gpChulidw;

    // 开度单位
    private String gpKaidudw;

    // 是否自动判断汛限(0:否 1:是)
    private Integer gpIspdjx;

    public String getGpId() {
        return gpId;
    }

    public void setGpId(String gpId) {
        this.gpId = gpId;
    }

    public String getGpZhanma() {
        return gpZhanma;
    }

    public void setGpZhanma(String gpZhanma) {
        this.gpZhanma = gpZhanma;
    }

    public String getGpSwcode() {
        return gpSwcode;
    }

    public void setGpSwcode(String gpSwcode) {
        this.gpSwcode = gpSwcode;
    }

    public String getGpName() {
        return gpName;
    }

    public void setGpName(String gpName) {
        this.gpName = gpName;
    }

    public String getGpNamejp() {
        return gpNamejp;
    }

    public void setGpNamejp(String gpNamejp) {
        this.gpNamejp = gpNamejp;
    }

    public String getGpType() {
        return gpType;
    }

    public void setGpType(String gpType) {
        this.gpType = gpType;
    }

    public BigDecimal getGpXyswrevise() {
        return gpXyswrevise;
    }

    public void setGpXyswrevise(BigDecimal gpXyswrevise) {
        this.gpXyswrevise = gpXyswrevise;
    }

    public BigDecimal getGpWswrevise() {
        return gpWswrevise;
    }

    public void setGpWswrevise(BigDecimal gpWswrevise) {
        this.gpWswrevise = gpWswrevise;
    }

    public BigDecimal getGpSwrevise() {
        return gpSwrevise;
    }

    public void setGpSwrevise(BigDecimal gpSwrevise) {
        this.gpSwrevise = gpSwrevise;
    }

    public String getGpKuronglv() {
        return gpKuronglv;
    }

    public void setGpKuronglv(String gpKuronglv) {
        this.gpKuronglv = gpKuronglv;
    }

    public String getfProvinceid() {
        return fProvinceid;
    }

    public void setfProvinceid(String fProvinceid) {
        this.fProvinceid = fProvinceid;
    }

    public String getfCityid() {
        return fCityid;
    }

    public void setfCityid(String fCityid) {
        this.fCityid = fCityid;
    }

    public String getfCountyid() {
        return fCountyid;
    }

    public void setfCountyid(String fCountyid) {
        this.fCountyid = fCountyid;
    }

    public BigDecimal getGpZshuiwei() {
        return gpZshuiwei;
    }

    public void setGpZshuiwei(BigDecimal gpZshuiwei) {
        this.gpZshuiwei = gpZshuiwei;
    }

    public BigDecimal getGpZkurong() {
        return gpZkurong;
    }

    public void setGpZkurong(BigDecimal gpZkurong) {
        this.gpZkurong = gpZkurong;
    }

    public BigDecimal getGpSshuiwei() {
        return gpSshuiwei;
    }

    public void setGpSshuiwei(BigDecimal gpSshuiwei) {
        this.gpSshuiwei = gpSshuiwei;
    }

    public BigDecimal getGpSkurong() {
        return gpSkurong;
    }

    public void setGpSkurong(BigDecimal gpSkurong) {
        this.gpSkurong = gpSkurong;
    }

    public BigDecimal getGpBshuiwei() {
        return gpBshuiwei;
    }

    public void setGpBshuiwei(BigDecimal gpBshuiwei) {
        this.gpBshuiwei = gpBshuiwei;
    }

    public BigDecimal getGpRongliang() {
        return gpRongliang;
    }

    public void setGpRongliang(BigDecimal gpRongliang) {
        this.gpRongliang = gpRongliang;
    }

    public BigDecimal getGpWshuiwei() {
        return gpWshuiwei;
    }

    public void setGpWshuiwei(BigDecimal gpWshuiwei) {
        this.gpWshuiwei = gpWshuiwei;
    }

    public BigDecimal getGpClxishu() {
        return gpClxishu;
    }

    public void setGpClxishu(BigDecimal gpClxishu) {
        this.gpClxishu = gpClxishu;
    }

    public String getGpFuzhedw() {
        return gpFuzhedw;
    }

    public void setGpFuzhedw(String gpFuzhedw) {
        this.gpFuzhedw = gpFuzhedw;
    }

    public String getGpFuzhedh() {
        return gpFuzhedh;
    }

    public void setGpFuzhedh(String gpFuzhedh) {
        this.gpFuzhedh = gpFuzhedh;
    }

    public String getGpLianxirren() {
        return gpLianxirren;
    }

    public void setGpLianxirren(String gpLianxirren) {
        this.gpLianxirren = gpLianxirren;
    }

    public BigDecimal getGpSwfazhi() {
        return gpSwfazhi;
    }

    public void setGpSwfazhi(BigDecimal gpSwfazhi) {
        this.gpSwfazhi = gpSwfazhi;
    }

    public BigDecimal getGpClfazhi() {
        return gpClfazhi;
    }

    public void setGpClfazhi(BigDecimal gpClfazhi) {
        this.gpClfazhi = gpClfazhi;
    }

    public BigDecimal getGpZmfazhi() {
        return gpZmfazhi;
    }

    public void setGpZmfazhi(BigDecimal gpZmfazhi) {
        this.gpZmfazhi = gpZmfazhi;
    }

    public Integer getfDeletemark() {
        return fDeletemark;
    }

    public void setfDeletemark(Integer fDeletemark) {
        this.fDeletemark = fDeletemark;
    }

    public Integer getfEnabledmark() {
        return fEnabledmark;
    }

    public void setfEnabledmark(Integer fEnabledmark) {
        this.fEnabledmark = fEnabledmark;
    }

    public String getfDescription() {
        return fDescription;
    }

    public void setfDescription(String fDescription) {
        this.fDescription = fDescription;
    }

    public Date getfCreatedate() {
        return fCreatedate;
    }

    public void setfCreatedate(Date fCreatedate) {
        this.fCreatedate = fCreatedate;
    }

    public String getfCreateuserid() {
        return fCreateuserid;
    }

    public void setfCreateuserid(String fCreateuserid) {
        this.fCreateuserid = fCreateuserid;
    }

    public String getfCreateusername() {
        return fCreateusername;
    }

    public void setfCreateusername(String fCreateusername) {
        this.fCreateusername = fCreateusername;
    }

    public Date getfModifydate() {
        return fModifydate;
    }

    public void setfModifydate(Date fModifydate) {
        this.fModifydate = fModifydate;
    }

    public String getfModifyuserid() {
        return fModifyuserid;
    }

    public void setfModifyuserid(String fModifyuserid) {
        this.fModifyuserid = fModifyuserid;
    }

    public String getfModifyusername() {
        return fModifyusername;
    }

    public void setfModifyusername(String fModifyusername) {
        this.fModifyusername = fModifyusername;
    }

    public String getGpGldanweri() {
        return gpGldanweri;
    }

    public void setGpGldanweri(String gpGldanweri) {
        this.gpGldanweri = gpGldanweri;
    }

    public String getGpGldwlxr() {
        return gpGldwlxr;
    }

    public void setGpGldwlxr(String gpGldwlxr) {
        this.gpGldwlxr = gpGldwlxr;
    }

    public String getGpGldwlxdh() {
        return gpGldwlxdh;
    }

    public void setGpGldwlxdh(String gpGldwlxdh) {
        this.gpGldwlxdh = gpGldwlxdh;
    }

    public Integer getGpYujinsj() {
        return gpYujinsj;
    }

    public void setGpYujinsj(Integer gpYujinsj) {
        this.gpYujinsj = gpYujinsj;
    }

    public String getGpDztype() {
        return gpDztype;
    }

    public void setGpDztype(String gpDztype) {
        this.gpDztype = gpDztype;
    }

    public Double getGpSort() {
        return gpSort;
    }

    public void setGpSort(Double gpSort) {
        this.gpSort = gpSort;
    }

    public Double getGpLog() {
        return gpLog;
    }

    public void setGpLog(Double gpLog) {
        this.gpLog = gpLog;
    }

    public Double getGpLat() {
        return gpLat;
    }

    public void setGpLat(Double gpLat) {
        this.gpLat = gpLat;
    }

    public String getGpRemarks() {
        return gpRemarks;
    }

    public void setGpRemarks(String gpRemarks) {
        this.gpRemarks = gpRemarks;
    }

    public String getGpChulidw() {
        return gpChulidw;
    }

    public void setGpChulidw(String gpChulidw) {
        this.gpChulidw = gpChulidw;
    }

    public String getGpKaidudw() {
        return gpKaidudw;
    }

    public void setGpKaidudw(String gpKaidudw) {
        this.gpKaidudw = gpKaidudw;
    }

    public Integer getGpIspdjx() {
        return gpIspdjx;
    }

    public void setGpIspdjx(Integer gpIspdjx) {
        this.gpIspdjx = gpIspdjx;
    }
}