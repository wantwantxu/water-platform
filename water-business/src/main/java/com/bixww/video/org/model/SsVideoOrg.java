package com.bixww.video.org.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * 视频组织/设备树节点（机构与摄像机同表，node_type 区分）。
 */
@TableName("ss_video_org")
public class SsVideoOrg {

    @TableId
    private String id;

    @ApiModelProperty("父节点ID（根为空）")
    private String parentId;

    @ApiModelProperty("名称（机构名/设备名）")
    private String name;

    @ApiModelProperty("节点类型 org=机构 / device=摄像机")
    private String nodeType;

    @ApiModelProperty("来源平台 hikvision/ezviz/dahua/nvr/local")
    private String platformType;

    @ApiModelProperty("设备类型 枪机/球机(PTZ)/半球/热成像")
    private String deviceType;

    @ApiModelProperty("通道号")
    private String channelNo;

    @ApiModelProperty("IP")
    private String ip;

    @ApiModelProperty("状态 1=在线 0=离线")
    private Integer status;

    @ApiModelProperty("播放地址 rtsp/hls/flv")
    private String streamUrl;

    @ApiModelProperty("关联测站编码")
    private String stcd;

    private Integer sort;

    private Date createTime;

    @TableField(exist = false)
    private List<SsVideoOrg> children = new java.util.ArrayList<>();

    @TableField(exist = false)
    private Long deviceCount;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getParentId() { return parentId; }
    public void setParentId(String parentId) { this.parentId = parentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNodeType() { return nodeType; }
    public void setNodeType(String nodeType) { this.nodeType = nodeType; }
    public String getPlatformType() { return platformType; }
    public void setPlatformType(String platformType) { this.platformType = platformType; }
    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }
    public String getChannelNo() { return channelNo; }
    public void setChannelNo(String channelNo) { this.channelNo = channelNo; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getStreamUrl() { return streamUrl; }
    public void setStreamUrl(String streamUrl) { this.streamUrl = streamUrl; }
    public String getStcd() { return stcd; }
    public void setStcd(String stcd) { this.stcd = stcd; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public List<SsVideoOrg> getChildren() { return children; }
    public void setChildren(List<SsVideoOrg> children) { this.children = children; }
    public Long getDeviceCount() { return deviceCount; }
    public void setDeviceCount(Long deviceCount) { this.deviceCount = deviceCount; }
}
