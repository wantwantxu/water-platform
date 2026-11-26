package com.bixww.ss.service.impl;

import com.bixww.ss.mapper.SsAiKnowledgeBaseMapper;
import com.bixww.ss.model.SsAiKnowledgeBase;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.ss.service.SsAiKnowledgeBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class SsAiKnowledgeBaseServiceImpl implements SsAiKnowledgeBaseService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SsAiKnowledgeBaseMapper mapper;

    @Override
    public List<SsAiKnowledgeBase> list(SsAiQuery query) {
        return mapper.list(query);
    }

    @Override
    public int save(SsAiKnowledgeBase model) {
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        if (model.getDocs() == null) {
            model.setDocs(0);
        }
        if (model.getBuildStatus() == null) {
            model.setBuildStatus("未构建");
        }
        return mapper.insert(model);
    }

    @Override
    public int update(SsAiKnowledgeBase model) {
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
    public int triggerBuild(Integer id) {
        SsAiKnowledgeBase model = mapper.selectById(id);
        if (model == null) {
            return 0;
        }
        model.setBuildStatus("构建中");
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return mapper.updateById(model);
    }
}
