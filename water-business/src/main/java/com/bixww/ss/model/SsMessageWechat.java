package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_MESSAGE_WECHAT")
public class SsMessageWechat {

  @TableId(value = "id",type = IdType.AUTO)
  private Integer id;

  private String name;
  private String apiurl;
  private String corpid;
  private String agentid;
  private String secret;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getApiurl() {
    return apiurl;
  }

  public void setApiurl(String apiurl) {
    this.apiurl = apiurl;
  }


  public String getCorpid() {
    return corpid;
  }

  public void setCorpid(String corpid) {
    this.corpid = corpid;
  }


  public String getAgentid() {
    return agentid;
  }

  public void setAgentid(String agentid) {
    this.agentid = agentid;
  }


  public String getSecret() {
    return secret;
  }

  public void setSecret(String secret) {
    this.secret = secret;
  }

}
