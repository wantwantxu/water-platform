package com.bixww.video.platform.dto;

import com.bixww.video.platform.model.SsVideoPlatform;
import lombok.Data;

import java.util.List;

@Data
public class VideoPlatformSyncRequest {
    private SsVideoPlatform platform;
    private List<VideoPlatformRemoteCamera> cameras;
    private String parentOrgId;
    private String operator;
}
