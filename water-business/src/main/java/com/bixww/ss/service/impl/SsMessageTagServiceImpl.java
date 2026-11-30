package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessageTagConvert;
import com.bixww.ss.dto.SsMessageTagDto;
import com.bixww.ss.mapper.SsMessageTagMapper;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageTagService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsMessageTagServiceImpl implements SsMessageTagService {

    @Autowired
    private SsMessageTagMapper mapper;


    @Override
    public List<SsMessageTagDto> list(SsQuery query) {
        return SsMessageTagConvert.INSTANCE.convert(mapper.selectList(new QueryWrapperX<>()));
    }

    @Override
    public int deleteByID(SsQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsMessageTagDto ssMessageTagDto) {
        return mapper.updateById(SsMessageTagConvert.INSTANCE.convert(ssMessageTagDto));
    }

    @Override
    public int insert(SsMessageTagDto ssMessageTagDto) {
        return mapper.insert(SsMessageTagConvert.INSTANCE.convert(ssMessageTagDto));
    }
}
