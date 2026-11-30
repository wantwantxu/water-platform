package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_MESSAGE_AUDIO")
public class SsMessageAudio {

  @TableId(value = "id",type = IdType.AUTO)
  private Integer id;
  private String simid;
  private String host;
  private String topic;


  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getSimid() {
    return simid;
  }

  public void setSimid(String simid) {
    this.simid = simid;
  }


  public String getHost() {
    return host;
  }

  public void setHost(String host) {
    this.host = host;
  }


  public String getTopic() {
    return topic;
  }

  public void setTopic(String topic) {
    this.topic = topic;
  }

}
