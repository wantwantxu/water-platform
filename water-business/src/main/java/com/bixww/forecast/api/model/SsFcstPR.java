package com.bixww.forecast.api.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 降雨径流关系表;ss_fcst_p_r数据表的PO对象
 * @date : 2025-9-1
 */
@TableName("ss_fcst_p_r")
@Schema(description = "降雨径流关系表")
public class SsFcstPR implements Serializable,Cloneable{
    /** 主键,; */
    @TableId(type = IdType.AUTO)
    @Schema(description ="主键ID", example = "1")
    private int id ;

    /** 前期影响雨量（mm）,; */
    @ExcelProperty(index = 1)  // 第1列
    @Schema(description ="前期影响雨量(mm)", example = "10.5")
    private Double pa ;

    /** 降雨量,; */
    @ExcelProperty(index = 2)  // 第1列
    @Schema(description ="降雨量(mm)", example = "25.3")
    private Double p ;

    /** 径流量,; */
    @ExcelProperty(index = 3)  // 第1列
    @Schema(description ="径流量(mm)", example = "15.8")
    private Double r ;

    /** 对象ID,; */
    @ExcelProperty(index = 4)  // 第1列
    @Schema(description ="对象ID", example = "obj001")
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
    public Double getPa(){
        return this.pa;
    }
    /** 前期影响雨量（mm）,; */
    public void setPa(Double pa){
        this.pa=pa;
    }
    /** 降雨量,; */
    public Double getP(){
        return this.p;
    }
    /** 降雨量,; */
    public void setP(Double p){
        this.p=p;
    }
    /** 径流量,; */
    public Double getR(){
        return this.r;
    }
    /** 径流量,; */
    public void setR(Double r){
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
