package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsAiKnowledgeBase;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsAiKnowledgeBaseMapper extends BaseMapper<SsAiKnowledgeBase> {

    default List<SsAiKnowledgeBase> list(SsAiQuery query) {
        QueryWrapper<SsAiKnowledgeBase> wrapper = new QueryWrapper<>();
        if (query != null && StringUtils.isNotBlank(query.getKeyword())) {
            wrapper.like("name", query.getKeyword());
        }
        wrapper.orderByDesc("id");
        return selectList(wrapper);
    }
}
