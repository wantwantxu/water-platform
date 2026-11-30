package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_PA")
public class SsPa {
    @TableId(value ="id",type= IdType.AUTO)
    private String id;
    /**
     * 测站编码
     */
    private String stcd;
    /**
     * 测站名称
     */
    private String stnm;
    /**
     * 雨量
     */
    private String dyp;

    /**
     * pa值
     */
    private String paValue;

    /**
     * 日期
     */
    private String tm;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getDyp() {
        return dyp;
    }

    public void setDyp(String dyp) {
        this.dyp = dyp;
    }

    public String getPaValue() {
        return paValue;
    }

    public void setPaValue(String paValue) {
        this.paValue = paValue;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }



    @Override
    public String toString() {
        return "SsPa{" +
                "id='" + id + '\'' +
                ", stcd='" + stcd + '\'' +
                ", stnm='" + stnm + '\'' +
                ", dyp='" + dyp + '\'' +
                ", paValue='" + paValue + '\'' +
                ", tm='" + tm + '\'' +
                '}';
    }
}
