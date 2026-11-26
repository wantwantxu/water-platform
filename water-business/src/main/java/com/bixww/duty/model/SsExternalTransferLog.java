package com.bixww.duty.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.util.Date;

 /**
 * 外部数据补发日志;
 * @date : 2025-4-23
 */
@ApiModel(value = "外部数据补发日志",description = "")
@TableName("ss_external_transfer_log")
public class SsExternalTransferLog implements Serializable,Cloneable{
     /** ID */
     @ApiModelProperty(name = "ID",notes = "")
     @TableId(type = IdType.AUTO)
     private Integer id ;
     /** 站码 */
     @ApiModelProperty(name = "站码",notes = "")
     private String stcd ;
     /** 站名 */
     @ApiModelProperty(name = "站名",notes = "")
     private String stnm ;
     /** 数据内容 */
     @ApiModelProperty(name = "数据内容",notes = "")
     private String dataContent ;
     /** 发送时间 */
     @ApiModelProperty(name = "发送时间",notes = "")
     private Date sendTime ;
     /** 状态 */
     @ApiModelProperty(name = "状态",notes = "")
     private Integer status ;
     /** 外部系统响应 */
     @ApiModelProperty(name = "外部系统响应",notes = "")
     private String externalResponse ;
     /** 失败原因 */
     @ApiModelProperty(name = "失败原因",notes = "")
     private String failureReason ;
     /** 创建时间 */
     @ApiModelProperty(name = "创建时间",notes = "")
     private Date createdAt ;

     /** ID */
     public Integer getId(){
         return this.id;
     }
     /** ID */
     public void setId(Integer id){
         this.id=id;
     }

      public String getStcd() {
           return stcd;
      }

      public void setStcd(String stcd) {
           this.stcd = stcd;
      }

      public String getStnm() {
           return stnm;
      }

      public void setStnm(String stnm) {
           this.stnm = stnm;
      }

      /** 数据内容 */
     public String getDataContent(){
         return this.dataContent;
     }
     /** 数据内容 */
     public void setDataContent(String dataContent){
         this.dataContent=dataContent;
     }
     /** 发送时间 */
     public Date getSendTime(){
         return this.sendTime;
     }
     /** 发送时间 */
     public void setSendTime(Date sendTime){
         this.sendTime=sendTime;
     }
     /** 状态 */
     public Integer getStatus(){
         return this.status;
     }
     /** 状态 */
     public void setStatus(Integer status){
         this.status=status;
     }
     /** 外部系统响应 */
     public String getExternalResponse(){
         return this.externalResponse;
     }
     /** 外部系统响应 */
     public void setExternalResponse(String externalResponse){
         this.externalResponse=externalResponse;
     }
     /** 失败原因 */
     public String getFailureReason(){
         return this.failureReason;
     }
     /** 失败原因 */
     public void setFailureReason(String failureReason){
         this.failureReason=failureReason;
     }
     /** 创建时间 */
     public Date getCreatedAt(){
         return this.createdAt;
     }
     /** 创建时间 */
     public void setCreatedAt(Date createdAt){
         this.createdAt=createdAt;
     }
 }