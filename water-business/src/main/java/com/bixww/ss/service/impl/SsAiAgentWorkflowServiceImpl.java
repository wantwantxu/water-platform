package com.bixww.ss.service.impl;

import com.bixww.ss.mapper.SsAiAgentWorkflowMapper;
import com.bixww.ss.model.SsAiAgentWorkflow;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.ss.service.SsAiAgentWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class SsAiAgentWorkflowServiceImpl implements SsAiAgentWorkflowService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SsAiAgentWorkflowMapper mapper;

    @Override
    public List<SsAiAgentWorkflow> list(SsAiQuery query) {
        return mapper.list(query);
    }

    @Override
    public int save(SsAiAgentWorkflow model) {
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        if (model.getStatus() == null) {
            model.setStatus("停用");
        }
        return mapper.insert(model);
    }

    @Override
    public int update(SsAiAgentWorkflow model) {
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return mapper.updateById(model);
    }

    @Override
    public int deleteById(SsAiQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int deleteMultiple(ArrayList<String> idList) {
        if (idList == null || idList.size() == 0) {
            return 1;
        }
        return mapper.deleteBatchIds(idList);
    }
 
    @Override
    public int toggleStatus(Integer id) {
        SsAiAgentWorkflow model = mapper.selectById(id);
        if (model == null) {
            return 0;
        }
        model.setStatus("运行中".equals(model.getStatus()) ? "停用" : "运行中");
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return mapper.updateById(model);
    }

    @Override
    public String run(Integer id) {
        SsAiAgentWorkflow model = mapper.selectById(id);
        if (model == null) {
            return "工作流不存在";
        }
        model.setAvgCost("3.8s");
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        mapper.updateById(model);
        return "工作流执行完成";
    }
}
