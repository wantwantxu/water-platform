
package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.TableId;
import com.bixww.ss.query.SsQuery;

/**
 * 河心州岛实体
 */
public class SsHexinzhouislandInfo {
  /**
   * 编号
   */
  @TableId
  private String id;

  /**
   * 名称
   */
  private String name;

  /**
   * 地址
   */
  private String address;

  /**
   * 经度
   */
  private double lgtd;

  /**
   * 维度
   */
  private double lttd;

  /**
   * 区域面积
   */
  private double area;

  /**
   * 人口
   */
  private long population;

  /**
   * 对外通道
   */
  private String roadtype;

  /**
   * 准备转移
   */
  private double prepareTransfer;

  /**
   * 立即转移
   */
  private double immediatelyTransfer;

  /**
   * 联系人
   */
  private String contactUser;

  /**
   * 联系电话
   */
  private String contactNumber;

  /**
   * 行政区代码
   */
  private String addvcd;

  /**
   * 行政区名称
   */
  private String addvnm;


  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }


  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }


  public double getLgtd() {
    return lgtd;
  }

  public void setLgtd(double lgtd) {
    this.lgtd = lgtd;
  }


  public double getLttd() {
    return lttd;
  }

  public void setLttd(double lttd) {
    this.lttd = lttd;
  }


  public double getArea() {
    return area;
  }

  public void setArea(double area) {
    this.area = area;
  }


  public long getPopulation() {
    return population;
  }

  public void setPopulation(long population) {
    this.population = population;
  }


  public String getRoadtype() {
    return roadtype;
  }

  public void setRoadtype(String roadtype) {
    this.roadtype = roadtype;
  }


  public double getPrepareTransfer() {
    return prepareTransfer;
  }

  public void setPrepareTransfer(double prepareTransfer) {
    this.prepareTransfer = prepareTransfer;
  }


  public double getImmediatelyTransfer() {
    return immediatelyTransfer;
  }

  public void setImmediatelyTransfer(double immediatelyTransfer) {
    this.immediatelyTransfer = immediatelyTransfer;
  }


  public String getContactUser() {
    return contactUser;
  }

  public void setContactUser(String contactUser) {
    this.contactUser = contactUser;
  }


  public String getContactNumber() {
    return contactNumber;
  }

  public void setContactNumber(String contactNumber) {
    this.contactNumber = contactNumber;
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

  @Override
  public String toString() {
    return "SsHexinzhouislandInfo{" +
            ", id='" + id + '\'' +
            "name='" + name + '\'' +
            ", address='" + address + '\'' +
            ", lgtd=" + lgtd +
            ", lttd=" + lttd +
            ", area=" + area +
            ", population=" + population +
            ", roadtype='" + roadtype + '\'' +
            ", prepareTransfer=" + prepareTransfer +
            ", immediatelyTransfer=" + immediatelyTransfer +
            ", contactUser='" + contactUser + '\'' +
            ", contactNumber='" + contactNumber + '\'' +
            ", addvcd='" + addvcd + '\'' +
            ", addvnm='" + addvnm + '\'' +
            '}';
  }

  /**
   * 实体对象转换query对象
   * @param ssHexinzhouislandInfo
   * @return
   */
  public SsQuery getQuery(SsHexinzhouislandInfo ssHexinzhouislandInfo){
    SsQuery ssQuery = new SsQuery();
    ssQuery.setName(ssHexinzhouislandInfo.getName());
    ssQuery.setId(ssHexinzhouislandInfo.getId());
    ssQuery.setAddress(ssHexinzhouislandInfo.getAddress());
    ssQuery.setLgtd(ssHexinzhouislandInfo.getLgtd());
    ssQuery.setLttd(ssHexinzhouislandInfo.getLttd());
    ssQuery.setArea(ssHexinzhouislandInfo.getArea());
    ssQuery.setPopulation(ssHexinzhouislandInfo.getPopulation());
    ssQuery.setRoadtype(ssHexinzhouislandInfo.getRoadtype());
    ssQuery.setPrepareTransfer(ssHexinzhouislandInfo.getPrepareTransfer());
    ssQuery.setImmediatelyTransfer(ssHexinzhouislandInfo.getImmediatelyTransfer());
    ssQuery.setContactNumber(ssHexinzhouislandInfo.getContactNumber());
    ssQuery.setContactUser(ssHexinzhouislandInfo.getContactUser());
    ssQuery.setAddvcd(ssHexinzhouislandInfo.getAddvcd());
    ssQuery.setAddvnm(ssHexinzhouislandInfo.getAddvnm());
    return ssQuery;
  }
}

