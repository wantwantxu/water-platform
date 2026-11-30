package com.bixww.ss.service.impl;
import com.bixww.ss.mapper.SsHuananConfSyqMapper;
import com.bixww.ss.model.SsHuananConfSyq;
import com.bixww.ss.query.SsHuananConfSyqQuery;
import com.bixww.ss.service.SsHuananConfSyqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class SsHuananConfSyqServiceImpl implements SsHuananConfSyqService {

    @Autowired
    private SsHuananConfSyqMapper mapper;



    @Override
    public List<SsHuananConfSyq> list(SsHuananConfSyqQuery query) {
        List<SsHuananConfSyq>  list=mapper.list(query);
        return list;

    }

    @Override
    public int deleteByID(SsHuananConfSyq ssHuananConfSyq) {
        return mapper.deleteById(ssHuananConfSyq.getId());
    }

    @Override
    public int update(SsHuananConfSyq ssHuananConfSyq) {
        return mapper.updateById(ssHuananConfSyq);
    }

    @Override
    public int insert(SsHuananConfSyq ssHuananConfSyq) {
        return mapper.insert(ssHuananConfSyq);
    }
}
