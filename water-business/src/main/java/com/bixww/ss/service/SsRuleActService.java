package com.bixww.ss.service;


import com.bixww.ss.dto.SsRuleActDto;
import com.bixww.ss.model.SsInferFlowConfig;
import com.bixww.ss.query.SsRuleActQuery;

import java.util.ArrayList;
import java.util.List;

public interface SsRuleActService {
    public List<SsRuleActDto> list(SsRuleActQuery query);

    List<SsRuleActDto> listStnm(SsRuleActQuery queryParam);

    int save(SsRuleActDto ssRuleActDto);

    int delete(SsRuleActDto ssRuleActDto);

    int update(SsRuleActDto ssRuleActDto);

    int deleteMultiple(ArrayList<String> list);
}
