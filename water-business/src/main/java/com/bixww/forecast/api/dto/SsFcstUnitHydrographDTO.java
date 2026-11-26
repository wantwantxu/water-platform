package com.bixww.forecast.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.math.BigDecimal;

 /**
 * 单位线表;数据表的DTO对象
 * @author : http://www.yonsum.com
 * @date : 2025-9-1
 */
public class SsFcstUnitHydrographDTO implements Serializable,Cloneable{
    /** ; */
    @Schema(description ="")
    private int id ;
    /** 单位线唯一编码,; */
    @Schema(description ="单位线唯一编码")
    private String hydrographCode ;
    /** 时段长度（小时）,; */
    @Schema(description ="时段长度（小时）")
    private int deltaT ;
    /** 序号,; */
    @Schema(description ="序号")
    private int t ;
    /** 流量,; */
    @Schema(description ="流量")
    private BigDecimal q ;
    /** 对象ID,; */
    @Schema(description ="对象ID")
    private String objectsId ;

    /** ; */
    public int getId(){
        return this.id;
    }
    /** ; */
    public void setId(int id){
        this.id=id;
    }
    /** 单位线唯一编码,; */
    public String getHydrographCode(){
        return this.hydrographCode;
    }
    /** 单位线唯一编码,; */
    public void setHydrographCode(String hydrographCode){
        this.hydrographCode=hydrographCode;
    }
    /** 时段长度（小时）,; */
    public int getDeltaT(){
        return this.deltaT;
    }
    /** 时段长度（小时）,; */
    public void setDeltaT(int deltaT){
        this.deltaT=deltaT;
    }
    /** 序号,; */
    public int getT(){
        return this.t;
    }
    /** 序号,; */
    public void setT(int t){
        this.t=t;
    }
    /** 流量,; */
    public BigDecimal getQ(){
        return this.q;
    }
    /** 流量,; */
    public void setQ(BigDecimal q){
        this.q=q;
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