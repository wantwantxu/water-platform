package com.bixww.sl.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class StDayevRDto {

    /**
     * 测站编码
     */
    @ExcelProperty(value = "测站编码")
    private String stcd;

    /**
     * 时间
     */
    @ExcelProperty(value = "时间")
    private Date tm;

    /**
     * 蒸发器类型
     */
    @ExcelProperty(value = "蒸发皿类型")
    private String eptp;

    /**
     * 日蒸发量
     */
    @ExcelProperty(value = "日蒸发量")
    private double dye;


    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }


    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }


    public String getEptp() {
        return eptp;
    }

    public void setEptp(String eptp) {
        this.eptp = eptp;
    }


    public double getDye() {
        return dye;
    }

    public void setDye(double dye) {
        this.dye = dye;
    }
}
