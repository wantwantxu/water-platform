package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessageCallConvert;
import com.bixww.ss.dto.SsMessageCallDto;
import com.bixww.ss.mapper.SsMessageCallMapper;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageCallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsMessageCallServiceImpl implements SsMessageCallService {

    @Autowired
    private SsMessageCallMapper mapper;

    @Override
    public List<SsMessageCallDto> list(SsQuery query) {
        return SsMessageCallConvert.INSTANCE.convert(mapper.list(query));
    }

    @Override
    public int deleteMultiple(ArrayList<String> idList) {
        return mapper.deleteMultiple(idList);
    }

    @Override
    public int deleteByID(SsQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsMessageCallDto ssMessageCallDto) {
        return mapper.updateById(SsMessageCallConvert.INSTANCE.convert(ssMessageCallDto));
    }

    @Override
    public int insert(SsMessageCallDto ssMessageCallDto) {
        return mapper.insert(SsMessageCallConvert.INSTANCE.convert(ssMessageCallDto));
    }
}
