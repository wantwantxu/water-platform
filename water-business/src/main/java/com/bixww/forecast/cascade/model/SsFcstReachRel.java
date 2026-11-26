package com.bixww.forecast.cascade.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/**
 * 梯级关系表;ss_fcst_reach_rel数据表的PO对象
 * @date : 2025-11-7
 */
@TableName("ss_fcst_reach_rel")
public class SsFcstReachRel implements Serializable,Cloneable{
    /**; */
    @TableId
    private int id;
    /**; */
    private String upstreamStcd;
    private String upstreamStnm;
    /**; */
    private String downstreamStcd;
    private String downstreamStnm;
    /** 表示流量如何传递-- 'outflow'：下泄流 = 下游入流         -- 'total_out'：上游总流量（含支流）传递         -- 'portion'：按比例传递（部分流入下游）,; */
    private String flowTransferType;
    /** 传递比例，比如分洪支流时用到（0.8 表示80%流入下游）,; */
    private Float flowTransferRatio;
    /** 水流传播时间（小时）,; */
    private Float delayTimeH;
    /** 距离,; */
    private Float distanceKm;
    /**; */
    private Integer orderIndex;
    /**; */
    private String remark;
    /** 衰减系数,通常介于 0.8 ~ 1.2 之间。当 attenuationCoeff < 1：表示传播过程中能量损失更大，洪峰被削弱。  当 attenuationCoeff > 1：表示传播较快或有集中汇流效应，洪峰略放大。,; */
    private Float attenuationCoeff;

    /**; */
    public int getId(){
        return this.id;
    }
    /**; */
    public void setId(int id){
        this.id=id;
    }
    /**; */
    public String getUpstreamStcd(){
        return this.upstreamStcd;
    }
    /**; */
    public void setUpstreamStcd(String upstreamStcd){
        this.upstreamStcd=upstreamStcd;
    }
    /**; */
    public String getUpstreamStnm(){
        return this.upstreamStnm;
    }
    /**; */
    public void setUpstreamStnm(String upstreamStnm){
        this.upstreamStnm=upstreamStnm;
    }
    /**; */
    public String getDownstreamStcd(){
        return this.downstreamStcd;
    }
    /**; */
    public void setDownstreamStcd(String downstreamStcd){
        this.downstreamStcd=downstreamStcd;
    }
    /**; */
    public String getDownstreamStnm(){
        return this.downstreamStnm;
    }
    /**; */
    public void setDownstreamStnm(String downstreamStnm){
        this.downstreamStnm=downstreamStnm;
    }
    /** 表示流量如何传递-- 'outflow'：下泄流 = 下游入流         -- 'total_out'：上游总流量（含支流）传递         -- 'portion'：按比例传递（部分流入下游）,; */
    public String getFlowTransferType(){
        return this.flowTransferType;
    }
    /** 表示流量如何传递-- 'outflow'：下泄流 = 下游入流         -- 'total_out'：上游总流量（含支流）传递         -- 'portion'：按比例传递（部分流入下游）,; */
    public void setFlowTransferType(String flowTransferType){
        this.flowTransferType=flowTransferType;
    }
    /** 传递比例，比如分洪支流时用到（0.8 表示80%流入下游）,; */
    public Float getFlowTransferRatio(){
        return this.flowTransferRatio;
    }
    /** 传递比例，比如分洪支流时用到（0.8 表示80%流入下游）,; */
    public void setFlowTransferRatio(float flowTransferRatio){
        this.flowTransferRatio=flowTransferRatio;
    }
    /** 水流传播时间（小时）,; */
    public Float getDelayTimeH(){
        return this.delayTimeH;
    }
    /** 水流传播时间（小时）,; */
    public void setDelayTimeH(float delayTimeH){
        this.delayTimeH=delayTimeH;
    }
    /** 距离,; */
    public Float getDistanceKm(){
        return this.distanceKm;
    }
    /** 距离,; */
    public void setDistanceKm(float distanceKm){
        this.distanceKm=distanceKm;
    }
    /**; */
    public Integer getOrderIndex(){
        return this.orderIndex;
    }
    /**; */
    public void setOrderIndex(Integer orderIndex){
        this.orderIndex=orderIndex;
    }
    /**; */
    public String getRemark(){
        return this.remark;
    }
    /**; */
    public void setRemark(String remark){
        this.remark=remark;
    }

    public Float getAttenuationCoeff() {
        return attenuationCoeff;
    }

    public void setAttenuationCoeff(Float attenuationCoeff) {
        this.attenuationCoeff = attenuationCoeff;
    }
}