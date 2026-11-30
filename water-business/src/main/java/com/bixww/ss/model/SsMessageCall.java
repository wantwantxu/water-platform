package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_MESSAGE_CALL")
public class SsMessageCall {

  @TableId(value = "id",type = IdType.AUTO)
  private Integer id;
  private String addvcd;
  private String addvnm;
  private String name;
  private String phone;
  private String status;

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getAddvcd() {
    return addvcd;
  }

  public void setAddvcd(String addvcd) {
    this.addvcd = addvcd;
  }


  public String getAddvnm() {
    return addvnm;
  }

  public void setAddvnm(String addvnm) {
    this.addvnm = addvnm;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }


  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

}
