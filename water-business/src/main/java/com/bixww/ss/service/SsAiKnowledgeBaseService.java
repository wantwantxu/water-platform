package com.bixww.ss.service;

import com.bixww.ss.model.SsAiKnowledgeBase;
import com.bixww.ss.query.SsAiQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsAiKnowledgeBaseService {

    List<SsAiKnowledgeBase> list(SsAiQuery query);

    int save(SsAiKnowledgeBase model);

    int update(SsAiKnowledgeBase model);

    int deleteById(SsAiQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int triggerBuild(Integer id);
}
