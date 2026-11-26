package com.bixww.threshold.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "外部数据补发日志",description = "")
@TableName("ss_config_external_transfer")
public class SsConfigExternalTransfer implements Serializable,Cloneable{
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
    /** 发送频率（5分钟，1小时） */
    @ApiModelProperty(name = "发送频率（5分钟，1小时）",notes = "")
    private Integer sendFrequency ;
    /** 浮动值 */
    @ApiModelProperty(name = "浮动值",notes = "")
    private Float floatingValue ;
    /** 参考值 */
    @ApiModelProperty(name = "参考值",notes = "")
    private Float originalValue ;
    /** 参考报文 */
    @ApiModelProperty(name = "参考报文",notes = "")
    private String originalMessage ;
    /** 是否启用 */
    @ApiModelProperty(name = "是否启用",notes = "")
    private Integer enable ;
    /** 目标IP地址 */
    @ApiModelProperty(name = "目标IP地址",notes = "")
    private String destinationIp ;
    /** 目标端口 */
    @ApiModelProperty(name = "目标端口",notes = "")
    private Integer destinationPort ;
    /** 创建时间 */
    @ApiModelProperty(name = "创建时间",notes = "")
    private Date createTime ;
    /** 更新时间 */
    @ApiModelProperty(name = "更新时间",notes = "")
    private Date updateTime ;
    /** 协议类型 */
    @ApiModelProperty(name = "协议类型",notes = "")
    private String protocol ;
    /** 开始时间 */
    @ApiModelProperty(name = "开始时间",notes = "")
    private Date startTime ;
    /** 结束时间 */
    @ApiModelProperty(name = "结束时间",notes = "")
    private Date endTime ;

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

    /** 发送频率（5分钟，1小时） */
    public Integer getSendFrequency(){
        return this.sendFrequency;
    }
    /** 发送频率（5分钟，1小时） */
    public void setSendFrequency(Integer sendFrequency){
        this.sendFrequency=sendFrequency;
    }
    /** 浮动值 */
    public Float getFloatingValue(){
        return this.floatingValue;
    }
    /** 浮动值 */
    public void setFloatingValue(Float floatingValue){
        this.floatingValue=floatingValue;
    }

    public Float getOriginalValue() {
        return originalValue;
    }
    public void setOriginalValue(Float originalValue) {
        this.originalValue = originalValue;
    }

    public String getOriginalMessage() {
        return originalMessage;
    }

    public void setOriginalMessage(String originalMessage) {
        this.originalMessage = originalMessage;
    }

    /** 是否启用 */
    public Integer getEnable(){
        return this.enable;
    }
    /** 是否启用 */
    public void setEnable(Integer enable){
        this.enable=enable;
    }
    /** 目标IP地址 */
    public String getDestinationIp(){
        return this.destinationIp;
    }
    /** 目标IP地址 */
    public void setDestinationIp(String destinationIp){
        this.destinationIp=destinationIp;
    }
    /** 目标端口 */
    public Integer getDestinationPort(){
        return this.destinationPort;
    }
    /** 目标端口 */
    public void setDestinationPort(Integer destinationPort){
        this.destinationPort=destinationPort;
    }
    /** 创建时间 */
    public Date getCreateTime(){
        return this.createTime;
    }
    /** 创建时间 */
    public void setCreateTime(Date createTime){
        this.createTime=createTime;
    }
    /** 更新时间 */
    public Date getUpdateTime(){
        return this.updateTime;
    }
    /** 更新时间 */
    public void setUpdateTime(Date updateTime){
        this.updateTime=updateTime;
    }
    /** 协议类型 */
    public String getProtocol(){
        return this.protocol;
    }
    /** 协议类型 */
    public void setProtocol(String protocol){
        this.protocol=protocol;
    }
    /** 开始时间 */
    public Date getStartTime(){
        return this.startTime;
    }
    /** 开始时间 */
    public void setStartTime(Date startTime){
        this.startTime=startTime;
    }
    /** 结束时间 */
    public Date getEndTime(){
        return this.endTime;
    }
    /** 结束时间 */
    public void setEndTime(Date endTime){
        this.endTime=endTime;
    }
}