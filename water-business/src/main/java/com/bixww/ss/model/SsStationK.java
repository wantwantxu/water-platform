package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_STATION_K")
public class SsStationK {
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
     * k值
     */
    private String kprice;

    /**
     * 最大值
     */
    private String maxValue;

    /**
     * 月份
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

    public String getKprice() {
        return kprice;
    }

    public void setKprice(String kprice) {
        this.kprice = kprice;
    }

    public String getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(String maxValue) {
        this.maxValue = maxValue;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }


    @Override
    public String toString() {
        return "SsStationK{" +
                "id='" + id + '\'' +
                ", stcd='" + stcd + '\'' +
                ", stnm='" + stnm + '\'' +
                ", kprice='" + kprice + '\'' +
                ", maxValue='" + maxValue + '\'' +
                ", tm='" + tm + '\'' +
                '}';
    }
}
