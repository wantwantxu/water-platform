package com.bixww.notify.notifyRule.service.impl;

import com.bixww.notify.notifyRule.mapper.SsTagMapper;
import com.bixww.notify.notifyRule.model.SsTag;
import com.bixww.notify.notifyRule.service.SsTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class SsTagServiceImpl implements SsTagService {
    @Autowired
    private SsTagMapper mapper;

    @Override
    public SsTag get(Integer id) {
        return mapper.selectById(id);
    }

    @Override
    public List<SsTag> list() {
        return mapper.list();
    }

    @Override
    public int save(SsTag tag) {
        return mapper.insert(tag);
    }

    @Override
    public int update(SsTag tag) {
        return mapper.updateById(tag);
    }

    @Override
    public int delete(Integer id) {
        SsTag ssTag = get(id);
        // 不是预置的 就可以删除
        if(null != ssTag && !ssTag.getSystemFlag()) {
            return mapper.deleteById(id);
        }
        return 0;
    }
}
