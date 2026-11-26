package com.bixww.video.ss.service.impl;
import com.bixww.video.ss.mapper.SsVideoConfigMapper;
import com.bixww.video.ss.model.SsVideoConfig;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.video.ss.service.SsVideoConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SsVideoConfigServiceImpl implements SsVideoConfigService {

    @Autowired
    private SsVideoConfigMapper ssVideoConfigMapper;


    @Override
    public SsVideoConfig list(SsVideoQuery query) {
        return ssVideoConfigMapper.list(query);
    }
}
