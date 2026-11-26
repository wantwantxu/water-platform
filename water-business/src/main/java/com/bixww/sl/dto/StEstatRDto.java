package com.bixww.sl.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class StEstatRDto {

    /**
     * 测站编码
     */
    @ExcelProperty(value = "测站编码")
    private String stcd;

    /**
     *  标志时间
     */
    @ExcelProperty(value = "标志时间")
    private Date idtm;

    /**
     * 统计时段标志
     */
    @ExcelProperty(value = "统计时段标志")
    private String sttdrcd;

    /**
     * 累计蒸发量
     */
    @ExcelProperty(value = "累计蒸发量")
    private double acce;


    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }


    public Date getIdtm() {
        return idtm;
    }

    public void setIdtm(Date idtm) {
        this.idtm = idtm;
    }


    public String getSttdrcd() {
        return sttdrcd;
    }

    public void setSttdrcd(String sttdrcd) {
        this.sttdrcd = sttdrcd;
    }


    public double getAcce() {
        return acce;
    }

    public void setAcce(double acce) {
        this.acce = acce;
    }
}
