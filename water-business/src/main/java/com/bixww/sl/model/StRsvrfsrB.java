package com.bixww.sl.model;


import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.util.Date;

/**
 * 库（湖）站汛限水位表表
 */
public class StRsvrfsrB implements Serializable {
  /**
   * 测站编码
   */
  @TableId
  private String stcd;
  /**
   * 开始年月
   */
  private String bgmd;
  /**
   * 结束年月
   */
  private String edmd;
  /**
   * 汛限水位
   */
  private double fsltdz;
  /**
   * 汛限库容
   */
  private double fsltdw;
  /**
   * 汛限类别
   */
  private String fstp;
  /**
   * 时间戳
   */
  private Date moditime;


  public String getStcd() {
    return stcd;
  }

  public void setStcd(String stcd) {
    this.stcd = stcd;
  }


  public String getBgmd() {
    return bgmd;
  }

  public void setBgmd(String bgmd) {
    this.bgmd = bgmd;
  }


  public String getEdmd() {
    return edmd;
  }

  public void setEdmd(String edmd) {
    this.edmd = edmd;
  }


  public double getFsltdz() {
    return fsltdz;
  }

  public void setFsltdz(double fsltdz) {
    this.fsltdz = fsltdz;
  }


  public double getFsltdw() {
    return fsltdw;
  }

  public void setFsltdw(double fsltdw) {
    this.fsltdw = fsltdw;
  }


  public String getFstp() {
    return fstp;
  }

  public void setFstp(String fstp) {
    this.fstp = fstp;
  }


  public Date getModitime() {
    return moditime;
  }

  public void setModitime(Date moditime) {
    this.moditime = moditime;
  }

}
