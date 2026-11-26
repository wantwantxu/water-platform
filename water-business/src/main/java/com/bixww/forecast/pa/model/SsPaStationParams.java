package com.bixww.forecast.pa.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

@TableName("ss_pa_station_params")
public class SsPaStationParams {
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
    private BigDecimal maxValue;


    //流域Id
    private String basinId;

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

    public BigDecimal getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(BigDecimal maxValue) {
        this.maxValue = maxValue;
    }


    public String getBasinId() {
        return basinId;
    }

    public void setBasinId(String basinId) {
        this.basinId = basinId;
    }

    @Override
    public String toString() {
        return "SsPaBsnmStcd{" +
                "id='" + id + '\'' +
                ", stcd='" + stcd + '\'' +
                ", stnm='" + stnm + '\'' +
                ", maxValue='" + maxValue + '\'' +
                ", bsinId='" + basinId + '\'' +
                '}';
    }
}
