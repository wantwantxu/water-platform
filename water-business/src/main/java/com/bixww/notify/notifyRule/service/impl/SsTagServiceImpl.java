package com.bixww.notify.notifyRule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
        if (tag.getName() != null && nameExists(tag.getName(), null)) {
            return 0;
        }
        return mapper.insert(tag);
    }

    @Override
    public int update(SsTag tag) {
        if (tag.getName() != null && nameExists(tag.getName(), tag.getId())) {
            return 0;
        }
        return mapper.updateById(tag);
    }

    private boolean nameExists(String name, Integer excludedId) {
        QueryWrapper<SsTag> query = new QueryWrapper<SsTag>().eq("name", name);
        if (excludedId != null) {
            query.ne("id", excludedId);
        }
        return mapper.selectCount(query) > 0;
    }

    @Override
    public int delete(Integer id) {
        SsTag ssTag = get(id);
        // 不是预置的 就可以删除
        if(null != ssTag && !Boolean.TRUE.equals(ssTag.getSystemFlag())) {
            return mapper.deleteById(id);
        }
        return 0;
    }
}
