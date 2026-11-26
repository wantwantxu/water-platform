package com.bixww.video.ss.service;


import com.bixww.video.ss.model.SsVideoConfig;
import com.bixww.video.ss.query.SsVideoQuery;

public interface SsVideoConfigService {

    SsVideoConfig list(SsVideoQuery query);
}
