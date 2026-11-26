package com.bixww.video.ss.service.impl;

import com.bixww.video.ss.dao.SsVideoDao;
import com.bixww.video.ss.dto.SsVideoDto;
import com.bixww.video.ss.mapper.SsVideoMapper;
import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.video.ss.service.SsVideoService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsVideoServiceImpl implements SsVideoService {

    @Autowired
    private SsVideoDao ssVideoDao;

    @Autowired
    private SsVideoMapper mapper;

    @Override
    public int batchInsert(List<SsVideo> list) {
        return ssVideoDao.batchInsert(list);
    }

    @Override
    public List<SsVideoDto> listWithStation(SsVideoQuery ssVideoQuery) {
        return ssVideoDao.listWithStation(ssVideoQuery);
    }

    @Override
    public List<SsVideo> list(SsVideoQuery ssVideoQuery) {
        return mapper.selectList(new QueryWrapperX<SsVideo>()
                .likeIfPresent("name", ssVideoQuery.getName())
                .eqIfPresent("comments", ssVideoQuery.getComments())
                .eqIfPresent("regionName", ssVideoQuery.getRegionName())
        );
    }

}
