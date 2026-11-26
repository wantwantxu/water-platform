package com.bixww.sl.model;
import com.baomidou.mybatisplus.annotation.TableId;
import com.bixww.sl.query.StQuery;
import java.util.Date;

/**
 * 日蒸发量实体
 */
public class StDayevR {

  /**
   * 测站编码
   */
  @TableId
  private String stcd;
  /**
   * 时间
   */
  private Date tm;

  /**
   * 蒸发器类型
   */
  private String eptp;

  /**
   * 日蒸发量
   */
  private double dye;


  public String getStcd() {
    return stcd;
  }

  public void setStcd(String stcd) {
    this.stcd = stcd;
  }

  public Date getTm() {
    return tm;
  }

  public void setTm(Date tm) {
    this.tm = tm;
  }

  public String getEptp() {
    return eptp;
  }

  public void setEptp(String eptp) {
    this.eptp = eptp;
  }


  public double getDye() {
    return dye;
  }

  public void setDye(double dye) {
    this.dye = dye;
  }

  public StQuery getQuery(StDayevR stDayevR) {
    StQuery stQuery = new StQuery();
    stQuery.setStcd(stDayevR.getStcd());
    return stQuery;
  }
}
