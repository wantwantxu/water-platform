package com.bixww.forecast.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.math.BigDecimal;

 /**
 * 降雨径流关系表;ss_fcst_p_r数据表的DTO对象
 * @author : http://www.yonsum.com
 * @date : 2025-9-1
 */
public class SsFcstPRDTO implements Serializable,Cloneable{
    @Schema(description ="主键,;",required = true)
    private int id ;
    @Schema(description ="前期影响雨量（mm）,;",required = true)
    private BigDecimal pa ;
    @Schema(description ="降雨量,;",required = true)
    private BigDecimal p ;
    @Schema(description ="径流量,;",required = true)
    private BigDecimal r ;
    @Schema(description ="对象ID,;",required = true)
    private String objectsId ;

    /** 主键,; */
    public int getId(){
        return this.id;
    }
    /** 主键,; */
    public void setId(int id){
        this.id=id;
    }
    /** 前期影响雨量（mm）,; */
    public BigDecimal getPa(){
        return this.pa;
    }
    /** 前期影响雨量（mm）,; */
    public void setPa(BigDecimal pa){
        this.pa=pa;
    }
    /** 降雨量,; */
    public BigDecimal getP(){
        return this.p;
    }
    /** 降雨量,; */
    public void setP(BigDecimal p){
        this.p=p;
    }
    /** 径流量,; */
    public BigDecimal getR(){
        return this.r;
    }
    /** 径流量,; */
    public void setR(BigDecimal r){
        this.r=r;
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