package com.bixww.forecast.objects.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
* 模型参数初始化表;
*/
@Schema(description = "模型参数初始化表")
@TableName("SS_FCST_MODEL_PARAMS")
public class SsFcstModelParams implements Serializable,Cloneable{
   /** ID */
   @TableId
   @Schema(description ="ID")
   private Integer id ;
   /** 模型参数名称 */
   @Schema(description ="模型参数名称")
   private String paramsName ;
   /** 模型参数值 */
   @Schema(description ="模型参数值")
   private Double initValue ;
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
   /** 模型参数名称 */
   public String getParamsName(){
       return this.paramsName;
   }
   /** 模型参数名称 */
   public void setParamsName(String paramsName){
       this.paramsName=paramsName;
   }

   public Double getInitValue() {
      return initValue;
   }

   public void setInitValue(Double initValue) {
      this.initValue = initValue;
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