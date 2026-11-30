package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

@TableName("SS_MESSAGE_HISTORY")
public class SsMessageHistory {

  @TableId(value = "id",type = IdType.AUTO)
  private Integer id;
  private String msgType;
  private String message;
  private String msgInfoType;
  private String msgInfoPhone;
  private String tm;
  private String name;
  private String sendStatus;
  private String receiptStatus;
  private long eventId;
  private String eventType;
  private String msgId;
  private String comments;
  private Integer warnFlowId;
  private String sendType;
  private Integer disId;


  public Integer getDisId() {
    return disId;
  }

  public void setDisId(Integer disId) {
    this.disId = disId;
  }

  public String getSendType() {
    return sendType;
  }

  public void setSendType(String sendType) {
    this.sendType = sendType;
  }

  public Integer getWarnFlowId() {
    return warnFlowId;
  }

  public void setWarnFlowId(Integer warnFlowId) {
    this.warnFlowId = warnFlowId;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getMsgType() {
    return msgType;
  }

  public void setMsgType(String msgType) {
    this.msgType = msgType;
  }


  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }


  public String getMsgInfoType() {
    return msgInfoType;
  }

  public void setMsgInfoType(String msgInfoType) {
    this.msgInfoType = msgInfoType;
  }


  public String getMsgInfoPhone() {
    return msgInfoPhone;
  }

  public void setMsgInfoPhone(String msgInfoPhone) {
    this.msgInfoPhone = msgInfoPhone;
  }


  public String getTm() {
    return tm;
  }

  public void setTm(String tm) {
    this.tm = tm;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public String getSendStatus() {
    return sendStatus;
  }

  public void setSendStatus(String sendStatus) {
    this.sendStatus = sendStatus;
  }


  public String getReceiptStatus() {
    return receiptStatus;
  }

  public void setReceiptStatus(String receiptStatus) {
    this.receiptStatus = receiptStatus;
  }


  public long getEventId() {
    return eventId;
  }

  public void setEventId(long eventId) {
    this.eventId = eventId;
  }


  public String getEventType() {
    return eventType;
  }

  public void setEventType(String eventType) {
    this.eventType = eventType;
  }


  public String getMsgId() {
    return msgId;
  }

  public void setMsgId(String msgId) {
    this.msgId = msgId;
  }


  public String getComments() {
    return comments;
  }

  public void setComments(String comments) {
    this.comments = comments;
  }
}
