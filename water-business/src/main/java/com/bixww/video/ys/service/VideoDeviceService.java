package com.bixww.video.ys.service;

import com.bixww.video.ys.dto.VideoDeviceDto;
import com.bixww.video.ys.dto.VideoDeviceStcdDto;
import com.bixww.video.ys.model.VideoDevice;
import com.bixww.video.ys.query.VideoQuery;

import java.util.List;

public interface VideoDeviceService {
    List<VideoDeviceDto> listByStcd(String stcd);

    List<VideoDeviceStcdDto> list(VideoQuery query);

    List<VideoDeviceDto> listByRvnm(VideoQuery query);
}
