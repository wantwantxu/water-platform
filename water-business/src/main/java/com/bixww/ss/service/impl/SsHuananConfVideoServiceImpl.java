package com.bixww.ss.service.impl;
import com.bixww.ss.mapper.SsHuananConfVideoMapper;
import com.bixww.ss.model.SsHuananConfVideo;
import com.bixww.ss.query.SsHuananConfVideoQuery;
import com.bixww.ss.service.SsHuananConfVideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SsHuananConfVideoServiceImpl implements SsHuananConfVideoService {

    @Autowired
    private SsHuananConfVideoMapper mapper;


    @Override
    public List<SsHuananConfVideo> list(SsHuananConfVideoQuery query) {
        return mapper.list(query);
    }

    @Override
    public int deleteByID(SsHuananConfVideo ssHuananConfVideo) {
        return mapper.deleteById(ssHuananConfVideo);
    }

    @Override
    public int update(SsHuananConfVideo ssHuananConfVideo) {
        return mapper.updateById(ssHuananConfVideo);
    }

    @Override
    public int insert(SsHuananConfVideo ssHuananConfVideo) {
        return mapper.insert(ssHuananConfVideo);
    }
}
