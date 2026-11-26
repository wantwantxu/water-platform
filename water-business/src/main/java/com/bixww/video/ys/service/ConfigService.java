package com.bixww.video.ys.service;

import com.bixww.video.ys.dto.GetTokenDto;
import com.bixww.video.ys.model.VideoDevice;

import java.util.List;

public interface ConfigService {

    public GetTokenDto getToken();

    public GetTokenDto getSelfToken();
}
