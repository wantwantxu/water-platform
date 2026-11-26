package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsAiAgentWorkflow;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsAiAgentWorkflowMapper extends BaseMapper<SsAiAgentWorkflow> {

    default List<SsAiAgentWorkflow> list(SsAiQuery query) {
        QueryWrapper<SsAiAgentWorkflow> wrapper = new QueryWrapper<>();
        if (query != null && StringUtils.isNotBlank(query.getKeyword())) {
            wrapper.like("name", query.getKeyword());
        }
        if (query != null && StringUtils.isNotBlank(query.getStatus())) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByDesc("id");
        return selectList(wrapper);
    }
}
