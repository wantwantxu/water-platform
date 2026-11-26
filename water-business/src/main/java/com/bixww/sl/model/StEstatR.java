package com.bixww.sl.model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.util.Date;

/**
 * 蒸发量统计实体
 */
public class StEstatR {

  /**
   * 测站编码
   */
  @TableId
  private String stcd;

  /**
   *  标志时间
   */
  private Date idtm;

  /**
   * 统计时段标志
   */
  private String sttdrcd;

  /**
   * 累计蒸发量
   */
  private double acce;


  public String getStcd() {
    return stcd;
  }

  public void setStcd(String stcd) {
    this.stcd = stcd;
  }


  public Date getIdtm() {
    return idtm;
  }

  public void setIdtm(Date idtm) {
    this.idtm = idtm;
  }

  public String getSttdrcd() {
    return sttdrcd;
  }

  public void setSttdrcd(String sttdrcd) {
    this.sttdrcd = sttdrcd;
  }


  public double getAcce() {
    return acce;
  }

  public void setAcce(double acce) {
    this.acce = acce;
  }

}
