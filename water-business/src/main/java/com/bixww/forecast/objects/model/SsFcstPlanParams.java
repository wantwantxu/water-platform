package com.bixww.forecast.objects.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

 /**
 * 模型参数表;
 * @author : http://www.chiner.pro
 * @date : 2025-3-25
 */
@Schema(description = "模型参数表")
@TableName("SS_FCST_PLAN_PARAMS")
public class SsFcstPlanParams implements Serializable,Cloneable{
    /** ID */
    @TableId(type = IdType.AUTO)
    @Schema(description ="ID")
    private Integer id ;
    /** 方案ID */
    @Schema(description ="方案ID")
    private Integer planId ;
    /** 模型参数名称 */
    @Schema(description ="模型参数名称")
    private String paramsName ;
    /** 模型参数值 */
    @Schema(description ="模型参数值")
    private String paramsValue ;
     /** 模型参数类型 */
     @Schema(description ="模型参数类型")
     private String paramsType;
    /** 备注 */
    @Schema(description ="备注")
    private String comments ;
    /** 模型ID */
    @Schema(description ="模型ID")
    private Integer modelId ;

    /** ID */
    public Integer getId(){
        return this.id;
    }
    /** ID */
    public void setId(Integer id){
        this.id=id;
    }
    /** 方案ID */
    public Integer getPlanId(){
        return this.planId;
    }
    /** 方案ID */
    public void setPlanId(Integer planId){
        this.planId=planId;
    }
    /** 模型参数名称 */
    public String getParamsName(){
        return this.paramsName;
    }
    /** 模型参数名称 */
    public void setParamsName(String paramsName){
        this.paramsName=paramsName;
    }

    public String getParamsValue() {
        return paramsValue;
    }

    public void setParamsValue(String paramsValue) {
        this.paramsValue = paramsValue;
    }

     public String getParamsType() {
         return paramsType;
     }

     public void setParamsType(String paramsType) {
         this.paramsType = paramsType;
     }

     /** 备注 */
    public String getComments(){
        return this.comments;
    }
    /** 备注 */
    public void setComments(String comments){
        this.comments=comments;
    }
    /** 模型ID */
    public Integer getModelId(){
        return this.modelId;
    }
    /** 模型ID */
    public void setModelId(Integer modelId){
        this.modelId=modelId;
    }
}