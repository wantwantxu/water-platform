package com.bixww.stats.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

 /**
 * 日统计-河道水情;ss_stats_water_day数据表的PO对象
 * @date : 2025-12-19
 */
@TableName("ss_stats_water_day")
public class SsStatsWaterDay implements Serializable,Cloneable{
    /** 测站编码*/
    @TableId
    private String stcd ;
    /** 日期（yyyy-mm-dd）*/
    private LocalDate tm ;
    /** 日平均水位 (m)*/
    private BigDecimal avgZ ;
    /** 日最高水位*/
    private BigDecimal maxZ ;
    /** 日最低水位*/
    private BigDecimal minZ ;
    /** 日平均流量 (m³/s)*/
    private BigDecimal avgQ ;

    /** 测站编码*/
    public String getStcd(){
        return this.stcd;
    }
    /** 测站编码*/
    public void setStcd(String stcd){
        this.stcd=stcd;
    }
    /** 日期（yyyy-mm-dd）*/
    public LocalDate getTm(){
        return this.tm;
    }
    /** 日期（yyyy-mm-dd）*/
    public void setTm(LocalDate tm){
        this.tm=tm;
    }
    /** 日平均水位 (m)*/
    public BigDecimal getAvgZ(){
        return this.avgZ;
    }
    /** 日平均水位 (m)*/
    public void setAvgZ(BigDecimal avgZ){
        this.avgZ=avgZ;
    }
    /** 日最高水位*/
    public BigDecimal getMaxZ(){
        return this.maxZ;
    }
    /** 日最高水位*/
    public void setMaxZ(BigDecimal maxZ){
        this.maxZ=maxZ;
    }
    /** 日最低水位*/
    public BigDecimal getMinZ(){
        return this.minZ;
    }
    /** 日最低水位*/
    public void setMinZ(BigDecimal minZ){
        this.minZ=minZ;
    }
    /** 日平均流量 (m³/s)*/
    public BigDecimal getAvgQ(){
        return this.avgQ;
    }
    /** 日平均流量 (m³/s)*/
    public void setAvgQ(BigDecimal avgQ){
        this.avgQ=avgQ;
    }
}