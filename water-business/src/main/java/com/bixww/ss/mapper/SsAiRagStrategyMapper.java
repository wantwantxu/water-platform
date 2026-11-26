package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsAiRagStrategy;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsAiRagStrategyMapper extends BaseMapper<SsAiRagStrategy> {

    default List<SsAiRagStrategy> list(SsAiQuery query) {
        QueryWrapper<SsAiRagStrategy> wrapper = new QueryWrapper<>();
        if (query != null && StringUtils.isNotBlank(query.getKeyword())) {
            wrapper.like("kb_name", query.getKeyword());
        }
        wrapper.orderByDesc("id");
        return selectList(wrapper);
    }
}
