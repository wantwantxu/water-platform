package com.bixww.ss.service.impl;

import com.bixww.ss.mapper.SsDataReceptionExpMapper;
import com.bixww.ss.model.SsDataReceptionExp;
import com.bixww.ss.query.SsYbjlQuery;
import com.bixww.ss.service.SsDataReceptionExpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsDataReceptionExpServiceImpl implements SsDataReceptionExpService {

    @Autowired
    private SsDataReceptionExpMapper mapper;

    @Override
    public List<SsDataReceptionExp> list(SsYbjlQuery ssYbjlQuery) {
        return mapper.list(ssYbjlQuery);
    }
}
