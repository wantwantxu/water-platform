package com.bixww.video.platform.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class VideoPlatformRemoteNode {
    private String remoteId;
    private String name;
    private List<VideoPlatformRemoteNode> children = new ArrayList<>();
}
