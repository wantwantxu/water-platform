package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_PA_BSNM_STCD")
public class SsPaBsnmStcd {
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
     * 最大值
     */
    private String maxValue;


    //流域Id
    private String bsnmId;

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

    public String getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(String maxValue) {
        this.maxValue = maxValue;
    }

    public String getBsnmId() {
        return bsnmId;
    }

    public void setBsnmId(String bsnmId) {
        this.bsnmId = bsnmId;
    }

    @Override
    public String toString() {
        return "SsPaBsnmStcd{" +
                "id='" + id + '\'' +
                ", stcd='" + stcd + '\'' +
                ", stnm='" + stnm + '\'' +
                ", maxValue='" + maxValue + '\'' +
                ", bsnmId='" + bsnmId + '\'' +
                '}';
    }
}
