package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_MESSAGE_CONFIG")
public class SsMessageConfig {
  @TableId(value = "id",type = IdType.AUTO)
  private Integer id;

  // 报警类型
  private String msgType;

  private String stcd;

  // 通知方式
  private String sendType;

  //接收人
  private String receiptPerson;

  //联系方式
  private String contactWay;

  private String inside;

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

  public String getStcd() {
    return stcd;
  }

  public void setStcd(String stcd) {
    this.stcd = stcd;
  }

  public String getSendType() {
    return sendType;
  }

  public void setSendType(String sendType) {
    this.sendType = sendType;
  }

  public String getReceiptPerson() {
    return receiptPerson;
  }

  public void setReceiptPerson(String receiptPerson) {
    this.receiptPerson = receiptPerson;
  }

  public String getContactWay() {
    return contactWay;
  }

  public void setContactWay(String contactWay) {
    this.contactWay = contactWay;
  }

  public String getInside() {
    return inside;
  }

  public void setInside(String inside) {
    this.inside = inside;
  }

  public SsMessageConfig() {
  }

  public SsMessageConfig(String msgType, String stcd, String sendType, String receiptPerson, String contactWay, String inside) {
    this.msgType = msgType;
    this.stcd = stcd;
    this.sendType = sendType;
    this.receiptPerson = receiptPerson;
    this.contactWay = contactWay;
    this.inside = inside;
  }
}
