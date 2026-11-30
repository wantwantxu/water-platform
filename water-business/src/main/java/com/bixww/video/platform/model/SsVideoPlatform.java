package com.bixww.video.platform.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * 三方视频平台接入配置（海康/萤石/大华/NVR）。
 */
@TableName("ss_video_platform")
public class SsVideoPlatform {

    @TableId
    private String id;

    @ApiModelProperty("配置名称")
    private String name;

    @ApiModelProperty("平台类型 hikvision/ezviz/dahua/nvr")
    private String platformType;

    @ApiModelProperty("平台地址 host:port")
    private String host;

    @ApiModelProperty("AppKey/账号")
    private String appKey;

    @ApiModelProperty("AppSecret/密码")
    private String appSecret;

    @ApiModelProperty("启用 1/0")
    private Integer enabled;

    @ApiModelProperty("上次同步时间")
    private Date lastSyncTime;

    private Date createTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPlatformType() { return platformType; }
    public void setPlatformType(String platformType) { this.platformType = platformType; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getAppKey() { return appKey; }
    public void setAppKey(String appKey) { this.appKey = appKey; }
    public String getAppSecret() { return appSecret; }
    public void setAppSecret(String appSecret) { this.appSecret = appSecret; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
    public Date getLastSyncTime() { return lastSyncTime; }
    public void setLastSyncTime(Date lastSyncTime) { this.lastSyncTime = lastSyncTime; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
