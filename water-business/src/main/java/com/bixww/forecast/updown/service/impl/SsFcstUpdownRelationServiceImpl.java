package com.bixww.forecast.updown.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.updown.dao.SsFcstUpdownRelationDao;
import com.bixww.forecast.updown.mapper.SsFcstUpdownRelationMapper;
import com.bixww.forecast.updown.model.SsFcstUpdownRelation;
import com.bixww.forecast.updown.service.SsFcstUpdownRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class SsFcstUpdownRelationServiceImpl implements SsFcstUpdownRelationService {
    @Autowired
    private SsFcstUpdownRelationMapper mapper;
    @Autowired
    private SsFcstUpdownRelationDao dao;


    @Override
    public int save(SsFcstUpdownRelation ssFcstUpdownRelation) {
        return mapper.insert(ssFcstUpdownRelation);
    }

    @Override
    public List<SsFcstUpdownRelation> list(SsFcstUpdownRelation ssFcstUpdownRelation) {
        return mapper.selectList(new QueryWrapper<>());
    }

    @Override
    public List<SsFcstUpdownRelation> listLatestByDownStcd(String downStcd) {
        return dao.listLatestByDownStcd(downStcd);
    }
}
