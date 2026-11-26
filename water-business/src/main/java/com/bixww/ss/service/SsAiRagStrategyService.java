package com.bixww.ss.service;

import com.bixww.ss.model.SsAiRagStrategy;
import com.bixww.ss.query.SsAiQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsAiRagStrategyService {

    List<SsAiRagStrategy> list(SsAiQuery query);

    int save(SsAiRagStrategy model);

    int update(SsAiRagStrategy model);

    int deleteById(SsAiQuery query);

    int deleteMultiple(ArrayList<String> idList);

    String test(String question, Integer strategyId);
}
