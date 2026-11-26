package com.bixww.ss.service;

import com.bixww.ss.model.SsAiAgentWorkflow;
import com.bixww.ss.query.SsAiQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsAiAgentWorkflowService {

    List<SsAiAgentWorkflow> list(SsAiQuery query);

    int save(SsAiAgentWorkflow model);

    int update(SsAiAgentWorkflow model);

    int deleteById(SsAiQuery query);

    int deleteMultiple(ArrayList<String> idList);

    int toggleStatus(Integer id);

    String run(Integer id);
}
