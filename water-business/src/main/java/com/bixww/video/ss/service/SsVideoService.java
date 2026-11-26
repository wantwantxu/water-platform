package com.bixww.video.ss.service;

import com.bixww.video.ss.dto.SsVideoDto;
import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.query.SsVideoQuery;

import java.util.List;

public interface SsVideoService {
    int batchInsert(List<SsVideo> list);

    List<SsVideoDto> listWithStation(SsVideoQuery ssVideoQuery);

    //查询所有视频站
    List<SsVideo> list(SsVideoQuery ssVideoQuery);
}
