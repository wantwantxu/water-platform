package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsRuleActConvert;
import com.bixww.ss.dto.SsRuleActDto;
import com.bixww.ss.mapper.SsRuleActMapper;
import com.bixww.ss.model.SsRuleAct;
import com.bixww.ss.query.SsRuleActQuery;
import com.bixww.ss.service.SsRuleActService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsRuleActServiceImpl implements SsRuleActService {
    @Autowired
    private SsRuleActMapper mapper;

    @Override
    public List<SsRuleActDto> list(SsRuleActQuery query){
        List<SsRuleAct> list = mapper.list(query);
        return SsRuleActConvert.INSTANCE.convertDTO(list);
    }

    @Override
    public List<SsRuleActDto> listStnm(SsRuleActQuery queryParam) {
        List<SsRuleAct> list = mapper.listStnm(queryParam);
        return SsRuleActConvert.INSTANCE.convertDTO(list);
    }

    @Override
    public int save(SsRuleActDto ssRuleActDto) {
        return mapper.insert(SsRuleActConvert.INSTANCE.convert(ssRuleActDto));
    }

    @Override
    public int delete(SsRuleActDto ssRuleActDto) {
        return mapper.deleteById(SsRuleActConvert.INSTANCE.convert(ssRuleActDto));
    }

    @Override
    public int update(SsRuleActDto ssRuleActDto) {
        return mapper.updateById(SsRuleActConvert.INSTANCE.convert(ssRuleActDto));
    }

    @Override
    public int deleteMultiple(ArrayList<String> list) {
        if (list != null && list.size() > 0) {
            return mapper.deleteBatchIds(list);
        } else {
            return 1;
        }
    }

}
