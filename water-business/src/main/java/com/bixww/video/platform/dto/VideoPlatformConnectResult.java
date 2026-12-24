package com.bixww.video.platform.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class VideoPlatformConnectResult {
    private boolean ok;
    private String message;
    private List<VideoPlatformRemoteNode> orgTree = new ArrayList<>();
    private List<VideoPlatformRemoteCamera> cameras = new ArrayList<>();
}
