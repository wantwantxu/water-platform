package com.bixww.ss.service.impl;

import com.bixww.ss.mapper.SsAiRagStrategyMapper;
import com.bixww.ss.model.SsAiRagStrategy;
import com.bixww.ss.query.SsAiQuery;
import com.bixww.ss.service.SsAiRagStrategyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class SsAiRagStrategyServiceImpl implements SsAiRagStrategyService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SsAiRagStrategyMapper mapper;

    @Override
    public List<SsAiRagStrategy> list(SsAiQuery query) {
        return mapper.list(query);
    }

    @Override
    public int save(SsAiRagStrategy model) {
        model.setUpdatedAt(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return mapper.insert(model);
    }

    @Override
    public int update(SsAiRagStrategy model) {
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
    public String test(String question, Integer strategyId) {
        SsAiRagStrategy strategy = mapper.selectById(strategyId);
        String mode = strategy == null ? "unknown" : strategy.getMode();
        Integer topK = strategy == null ? 0 : strategy.getTopK();
        return "RAG测试完成: mode=" + mode + ", topK=" + topK + ", question=" + question;
    }
}
