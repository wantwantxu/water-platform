package com.bixww.video.platform.dto;

import lombok.Data;

@Data
public class VideoPlatformRemoteCamera {
    private String remoteId;
    private String name;
    private String deviceType;
    private String ip;
    private String channelNo;
    private Integer status;
    /** 是否已同步到本地 */
    private Boolean synced;
}
