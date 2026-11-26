package com.bixww.forecast.objects.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.Date;

/**
 * 预报方案结果表
 */
@Schema(description = "预报方案结果表")
@TableName("SS_FCST_PLAN_RESULTS")
public class SsFcstPlanResults implements Serializable,Cloneable{
   /** ID */
   @Schema(description ="ID")
   @TableId(type = IdType.AUTO)
   private Integer id ;
   /** 方案ID */
   @Schema(description ="方案ID")
   private Integer planId ;
   /** 模型ID */
   @Schema(description ="模型ID")
   private Integer modelId ;
   /** 预报对象ID */
   @Schema(description ="预报对象ID")
   private String objectsId ;
   /** 水位 */
   @Schema(description ="水位")
   private Double z ;
   /** 流量 */
   @Schema(description ="流量")
   private Double q ;
   /** 模型计算得到的流量（未叠加基流） */
   @Schema(description = "模型计算流量（未叠加基流）")
   private Double calcQ;
   /** 时间 */
   @Schema(description ="时间")
   private Date tm ;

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
   /** 模型ID */
   public Integer getModelId(){
      return this.modelId;
   }
   /** 模型ID */
   public void setModelId(Integer modelId){
      this.modelId=modelId;
   }
   /** 预报对象ID */
   public String getObjectsId(){
      return this.objectsId;
   }
   /** 预报对象ID */
   public void setObjectsId(String objectsId){
      this.objectsId=objectsId;
   }

   public Double getZ() {
      return z;
   }

   public void setZ(Double z) {
      this.z = z;
   }

   /** 流量 */
   public Double getQ(){
      return this.q;
   }
   /** 流量 */
   public void setQ(Double q){
      this.q=q;
   }

   public Double getCalcQ() {
      return calcQ;
   }

   public void setCalcQ(Double calcQ) {
      this.calcQ = calcQ;
   }

   public Date getTm() {
      return tm;
   }

   public void setTm(Date tm) {
      this.tm = tm;
   }
}