package com.bixww.ss.service.impl;
import com.bixww.ss.mapper.SsHuananLogMapper;
import com.bixww.ss.model.SsHuananLog;
import com.bixww.ss.query.SsHuananLogQuery;
import com.bixww.ss.service.SsHuananLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SsHuananLogServiceImpl implements SsHuananLogService {

    @Autowired
    private SsHuananLogMapper mapper;



    @Override
    public List<SsHuananLog> list(SsHuananLogQuery query) {
        return mapper.list(query);
    }
}
