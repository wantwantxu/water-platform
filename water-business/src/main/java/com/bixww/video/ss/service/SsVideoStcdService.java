package com.bixww.video.ss.service;


import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.video.ss.query.SsVideoQuery;

import java.util.List;

public interface SsVideoStcdService {

    public SsVideoStcd list(SsVideoQuery query);

    public Integer update(SsVideoQuery query);

    public Integer delete(SsVideoQuery query);
}
