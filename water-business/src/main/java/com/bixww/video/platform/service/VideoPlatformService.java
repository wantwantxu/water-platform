package com.bixww.video.platform.service;

import com.bixww.video.platform.dto.VideoPlatformConnectResult;
import com.bixww.video.platform.dto.VideoPlatformSyncRequest;
import com.bixww.video.platform.model.SsVideoPlatform;

import java.util.List;
import java.util.Map;

public interface VideoPlatformService {

    List<SsVideoPlatform> list();

    int save(SsVideoPlatform platform);

    int delete(String id);

    VideoPlatformConnectResult connect(SsVideoPlatform platform);

    Map<String, Object> sync(VideoPlatformSyncRequest request);

    List<Map<String, Object>> syncLogs();
}
