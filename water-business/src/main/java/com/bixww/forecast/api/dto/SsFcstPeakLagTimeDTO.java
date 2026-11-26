package com.bixww.forecast.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.math.BigDecimal;

 /**
 * 洪峰滞时表;数据表的DTO对象
 * @date : 2025-9-1
 */
public class SsFcstPeakLagTimeDTO implements Serializable,Cloneable{
    /** ID,; */
    @Schema(description ="ID")
    private Integer id ;
    /** 前期影响雨量,; */
    @Schema(description ="前期影响雨量")
    private BigDecimal pa ;
    /** 降雨量下限,; */
    @Schema(description ="降雨量下限")
    private BigDecimal pMin ;
    /** 降雨量上限,; */
    @Schema(description ="降雨量上限")
    private BigDecimal pMax ;
    /** 洪峰滞时（小时）,; */
    @Schema(description ="洪峰滞时（小时）")
    private BigDecimal lagTime ;
    /** 对象ID,; */
    @Schema(description ="对象ID")
    private String objectsId ;

    /** ID,; */
    public int getId(){
        return this.id;
    }
    /** ID,; */
    public void setId(int id){
        this.id=id;
    }
    /** 前期影响雨量,; */
    public BigDecimal getPa(){
        return this.pa;
    }
    /** 前期影响雨量,; */
    public void setPa(BigDecimal pa){
        this.pa=pa;
    }
    /** 降雨量下限,; */
    public BigDecimal getPMin(){
        return this.pMin;
    }
    /** 降雨量下限,; */
    public void setPMin(BigDecimal pMin){
        this.pMin=pMin;
    }
    /** 降雨量上限,; */
    public BigDecimal getPMax(){
        return this.pMax;
    }
    /** 降雨量上限,; */
    public void setPMax(BigDecimal pMax){
        this.pMax=pMax;
    }
    /** 洪峰滞时（小时）,; */
    public BigDecimal getLagTime(){
        return this.lagTime;
    }
    /** 洪峰滞时（小时）,; */
    public void setLagTime(BigDecimal lagTime){
        this.lagTime=lagTime;
    }
    /** 对象ID,; */
    public String getObjectsId(){
        return this.objectsId;
    }
    /** 对象ID,; */
    public void setObjectsId(String objectsId){
        this.objectsId=objectsId;
    }
}