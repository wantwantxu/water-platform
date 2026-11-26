package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

@TableName("SS_STCD_FILES")
public class SsStcdFiles {

  @TableId(value = "id",type = IdType.AUTO)
  private Integer id;
  private String stcd;
  private String filePath;
  private Date tm;

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getStcd() {
    return stcd;
  }

  public void setStcd(String stcd) {
    this.stcd = stcd;
  }


  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }

  public Date getTm() {
    return tm;
  }

  public void setTm(Date tm) {
    this.tm = tm;
  }
}
