package com.bixww.video.ss.model;

/**
 * 视频管理
 */
public class SsVideo {

  /**
   * 标识
   */
  private String indexCode;
  /**
   * 名称
   */
  private String name;
  /**
   * 类型
   */
  private String resourceType;
  /**
   * 所属区域唯一标识
   */
  private String regionIndexCode;
  /**
   * 所属区域名称
   */
  private String regionName;
  /**
   * 父级唯一标识
   */
  private String parentIndexCode;
  /**
   * 备注
   */
  private String comments;
  /**
   * 播放地址
   */
  private String playAddress;
  /**
   * 状态
   */
  private String status;


  public String getIndexCode() {
    return indexCode;
  }

  public void setIndexCode(String indexCode) {
    this.indexCode = indexCode;
  }


  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public String getResourceType() {
    return resourceType;
  }

  public void setResourceType(String resourceType) {
    this.resourceType = resourceType;
  }


  public String getRegionIndexCode() {
    return regionIndexCode;
  }

  public void setRegionIndexCode(String regionIndexCode) {
    this.regionIndexCode = regionIndexCode;
  }


  public String getRegionName() {
    return regionName;
  }

  public void setRegionName(String regionName) {
    this.regionName = regionName;
  }


  public String getParentIndexCode() {
    return parentIndexCode;
  }

  public void setParentIndexCode(String parentIndexCode) {
    this.parentIndexCode = parentIndexCode;
  }


  public String getComments() {
    return comments;
  }

  public void setComments(String comments) {
    this.comments = comments;
  }

  public String getPlayAddress() {
    return playAddress;
  }

  public void setPlayAddress(String playAddress) {
    this.playAddress = playAddress;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  @Override
  public String toString() {
    return "SsVideo{" +
            "indexCode='" + indexCode + '\'' +
            ", name='" + name + '\'' +
            ", resourceType='" + resourceType + '\'' +
            ", regionIndexCode='" + regionIndexCode + '\'' +
            ", regionName='" + regionName + '\'' +
            ", parentIndexCode='" + parentIndexCode + '\'' +
            ", comments='" + comments + '\'' +
            '}';
  }
}
