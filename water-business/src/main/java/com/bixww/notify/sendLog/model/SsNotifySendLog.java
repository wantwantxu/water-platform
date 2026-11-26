package com.bixww.notify.sendLog.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息通知记录;
 * @date : 2025-6-26
 */
@ApiModel(value = "消息通知记录",description = "")
@TableName("ss_notify_send_log")
public class SsNotifySendLog implements Serializable,Cloneable{
    /** ID */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(name = "ID",notes = "")
    private Integer id;
    /** 发送通道sms/email/wechat/ding/voice */
    @ApiModelProperty(name = "发送通道sms/email/wechat/ding/voice",notes = "")
    private String notifyMethod;
    /** 接收方(手机号、邮箱、微信ID等) */
    @ApiModelProperty(name = "接收方(手机号、邮箱、微信ID等)",notes = "")
    private String target;
    /** 模板key */
    @ApiModelProperty(name = "模板key",notes = "")
    private String templateKey;
    /** 参数内容，存json */
    @ApiModelProperty(name = "参数内容，存json",notes = "")
    private String params;
    /** 发送状态 */
    @ApiModelProperty(name = "发送状态",notes = "")
    private String sendStatus;
     /** 发送状态 */
     @ApiModelProperty(name = "接收状态",notes = "")
     private String receiveStatus;
    /** 发送返回内容或错误信息 */
    @ApiModelProperty(name = "发送返回内容或错误信息",notes = "")
    private String response;
    /** 实际发送时间 */
    @ApiModelProperty(name = "实际发送时间",notes = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;
    /** 重试次数 */
    @ApiModelProperty(name = "重试次数",notes = "")
    private String retryCount;
    /**  */
    @ApiModelProperty(name = "",notes = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
     /** 平台标识 */
     @ApiModelProperty(name = "平台标识",notes = "")
     private String platform;
     /** 业务类型 */
     @ApiModelProperty(name = "业务类型",notes = "")
     private String businessKey;
    /** 业务ID */
    @ApiModelProperty(name = "业务ID",notes = "")
    private String businessId;
     /** 通知对象分类，如对内或对外internal、external */
     private String targetType;
    /** 与第三方平台交互的ID */
    private String outId;
    /** 备注 */
    private String comments;
    /** 计划发送时间（待通知） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime plannedSendTime;
    /** 通知规则级别 */
    private Integer notifyLevel;
    /** 通知规则ID */
    private Integer notifyRuleId;
    /** ID */
    public Integer getId(){
        return this.id;
    }
    /** ID */
    public void setId(Integer id){
        this.id=id;
    }
    /** 发送通道sms/email/wechat/ding/voice */
    public String getNotifyMethod() {
        return notifyMethod;
    }
    public void setNotifyMethod(String notifyMethod) {
        this.notifyMethod = notifyMethod;
    }

    /** 接收方(手机号、邮箱、微信ID等) */
    public String getTarget(){
        return this.target;
    }
    /** 接收方(手机号、邮箱、微信ID等) */
    public void setTarget(String target){
        this.target=target;
    }
    /** 模板key */
    public String getTemplateKey(){
        return this.templateKey;
    }
    /** 模板key */
    public void setTemplateKey(String templateKey){
        this.templateKey=templateKey;
    }
    /** 参数内容，存json */
    public String getParams(){
        return this.params;
    }
    /** 参数内容，存json */
    public void setParams(String params){
        this.params=params;
    }
    /** 发送返回内容或错误信息 */
    public String getResponse(){
        return this.response;
    }
    /** 发送返回内容或错误信息 */
    public void setResponse(String response){
        this.response=response;
    }
    /** 实际发送时间 */
    public LocalDateTime getSendTime(){
        return this.sendTime;
    }
    /** 实际发送时间 */
    public void setSendTime(LocalDateTime sendTime){
        this.sendTime=sendTime;
    }
    /** 重试次数 */
    public String getRetryCount(){
        return this.retryCount;
    }
    /** 重试次数 */
    public void setRetryCount(String retryCount){
        this.retryCount=retryCount;
    }
    /**  */
    public LocalDateTime getCreateTime(){
        return this.createTime;
    }
    /**  */
    public void setCreateTime(LocalDateTime createTime){
        this.createTime=createTime;
    }

     public String getPlatform() {
         return platform;
     }

     public void setPlatform(String platform) {
         this.platform = platform;
     }

     public String getBusinessKey() {
         return businessKey;
     }

     public void setBusinessKey(String businessKey) {
         this.businessKey = businessKey;
     }

     public String getSendStatus() {
         return sendStatus;
     }

     public void setSendStatus(String sendStatus) {
         this.sendStatus = sendStatus;
     }

     public String getReceiveStatus() {
         return receiveStatus;
     }

     public void setReceiveStatus(String receiveStatus) {
         this.receiveStatus = receiveStatus;
     }

     public String getTargetType() {
         return targetType;
     }

     public void setTargetType(String targetType) {
         this.targetType = targetType;
     }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getOutId() {
        return outId;
    }

    public void setOutId(String outId) {
        this.outId = outId;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDateTime getPlannedSendTime() {
        return plannedSendTime;
    }

    public void setPlannedSendTime(LocalDateTime plannedSendTime) {
        this.plannedSendTime = plannedSendTime;
    }

    public Integer getNotifyLevel() {
        return notifyLevel;
    }

    public void setNotifyLevel(Integer notifyLevel) {
        this.notifyLevel = notifyLevel;
    }

    public Integer getNotifyRuleId() {
        return notifyRuleId;
    }

    public void setNotifyRuleId(Integer notifyRuleId) {
        this.notifyRuleId = notifyRuleId;
    }
}