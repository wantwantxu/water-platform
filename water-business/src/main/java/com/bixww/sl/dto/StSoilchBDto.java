package com.bixww.sl.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class StSoilchBDto {

    /**
     * 测站编码
     */
    @TableId
    @ExcelProperty(value = "测站编码")
    private String stcd;
    /**
     * 土壤类别
     */
    @ExcelProperty(value = "土壤类别")
    private String sltp;
    /**
     * 土壤质量
     */
    @ExcelProperty(value = "土壤质量")
    private String sltx;
    /**
     * 土壤结构
     */
    @ExcelProperty(value = "土壤结构")
    private String sfbr;
    /**
     * 土壤比重
     */
    @ExcelProperty(value = "土壤比重")
    private double sspg;
    /**
     * 土壤干容量
     */
    @ExcelProperty(value = "土壤干容量")
    private double dsd;
    /**
     * 土壤孔隙度
     */
    @ExcelProperty(value = "土壤孔隙度")
    private double spor;
    /**
     * 饱和含水量
     */
    @ExcelProperty(value = "饱和含水量")
    private double shwc;
    /**
     * 田间持水量
     */
    @ExcelProperty(value = "田间持水量")
    private double fdcp;
    /**
     * 凋萎含水量
     */
    @ExcelProperty(value = "凋萎含水量")
    private double wlcp;
    /**
     * 备注
     */

    @ExcelProperty(value = "备注")
    private String comments;
    /**
     * 时间戳
     */
    @ExcelProperty(value = "时间戳")
    private Date moditime;


    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }


    public String getSltp() {
        return sltp;
    }

    public void setSltp(String sltp) {
        this.sltp = sltp;
    }


    public String getSltx() {
        return sltx;
    }

    public void setSltx(String sltx) {
        this.sltx = sltx;
    }


    public String getSfbr() {
        return sfbr;
    }

    public void setSfbr(String sfbr) {
        this.sfbr = sfbr;
    }


    public double getSspg() {
        return sspg;
    }

    public void setSspg(double sspg) {
        this.sspg = sspg;
    }


    public double getDsd() {
        return dsd;
    }

    public void setDsd(double dsd) {
        this.dsd = dsd;
    }


    public double getSpor() {
        return spor;
    }

    public void setSpor(double spor) {
        this.spor = spor;
    }


    public double getShwc() {
        return shwc;
    }

    public void setShwc(double shwc) {
        this.shwc = shwc;
    }


    public double getFdcp() {
        return fdcp;
    }

    public void setFdcp(double fdcp) {
        this.fdcp = fdcp;
    }


    public double getWlcp() {
        return wlcp;
    }

    public void setWlcp(double wlcp) {
        this.wlcp = wlcp;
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
