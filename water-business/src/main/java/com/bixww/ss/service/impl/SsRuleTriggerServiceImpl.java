package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsRuleTriggerConvert;
import com.bixww.ss.dto.SsRuleTriggerDto;
import com.bixww.ss.mapper.SsRuleTriggerMapper;
import com.bixww.ss.service.SsRuleTriggerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SsRuleTriggerServiceImpl implements SsRuleTriggerService {
    @Autowired
    private SsRuleTriggerMapper mapper;

    @Override
    public SsRuleTriggerDto get(String id) {
        return SsRuleTriggerConvert.INSTANCE.convert(mapper.get(id));
    }
}
