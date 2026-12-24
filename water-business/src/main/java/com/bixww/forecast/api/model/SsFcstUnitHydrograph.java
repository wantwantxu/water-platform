package com.bixww.forecast.api.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 单位线表;ss_fcst_unit_hydrograph数据表的PO对象
 * @author : http://www.yonsum.com
 * @date : 2025-9-5
 */
@TableName("ss_fcst_unit_hydrograph")
@Schema(description = "单位线表")
public class SsFcstUnitHydrograph implements Serializable,Cloneable{
    /** ; */
    @TableId(type = IdType.AUTO)
    @ExcelIgnore
    @Schema(description ="主键ID", example = "1")
    private int id;

    /** 单位线唯一编码,; */
    @ExcelIgnore
    @Schema(description ="单位线唯一编码", example = "UH001")
    private String hydrographCode;

    /** 时段长度（小时），例如1，3，6,; */
    @ExcelIgnore
    @Schema(description ="时段长度(小时)", example = "1")
    private int deltaT;

    /** 时段序号1,2,3...,; */
    @ExcelProperty(value = "时段序号", index = 0)  // 第1列
    @Schema(description ="时段序号", example = "1")
    private int stepNo;

    /** 单位线纵坐标值（无量纲）,; */
    @ExcelProperty(value = "值", index = 1)  // 第1列
    @Schema(description ="单位线纵坐标值(无量纲)", example = "0.5")
    private Double ordinateValue;

    /** 对象ID,; */
    @ExcelIgnore
    @Schema(description ="对象ID", example = "obj001")
    private String objectsId;

    /** 来源（实测、推求、经验公式）,; */
    @Schema(description ="来源(实测、推求、经验公式)", example = "实测")
    @ExcelIgnore
    private String source;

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
    /** 时段长度（小时），例如1，3，6,; */
    public int getDeltaT(){
        return this.deltaT;
    }
    /** 时段长度（小时），例如1，3，6,; */
    public void setDeltaT(int deltaT){
        this.deltaT=deltaT;
    }
    /** 时段序号1,2,3...,; */
    public int getStepNo(){
        return this.stepNo;
    }
    /** 时段序号1,2,3...,; */
    public void setStepNo(int stepNo){
        this.stepNo=stepNo;
    }
    /** 单位线纵坐标值（无量纲）,; */
    public Double getOrdinateValue(){
        return this.ordinateValue;
    }
    /** 单位线纵坐标值（无量纲）,; */
    public void setOrdinateValue(Double ordinateValue){
        this.ordinateValue=ordinateValue;
    }
    /** 对象ID,; */
    public String getObjectsId(){
        return this.objectsId;
    }
    /** 对象ID,; */
    public void setObjectsId(String objectsId){
        this.objectsId=objectsId;
    }
    /** 来源（实测、推求、经验公式）,; */
    public String getSource(){
        return this.source;
    }
    /** 来源（实测、推求、经验公式）,; */
    public void setSource(String source){
        this.source=source;
    }
}
