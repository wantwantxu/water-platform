package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessageDingConvert;
import com.bixww.ss.dto.SsMessageDingDto;
import com.bixww.ss.mapper.SsMessageDingMapper;
import com.bixww.ss.model.SsMessageDing;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageDingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsMessageDingServiceImpl implements SsMessageDingService {

    private static final String SECRET_MASK = "******";

    @Autowired
    private SsMessageDingMapper mapper;

    @Override
    public List<SsMessageDingDto> list(SsQuery query) {
        List<SsMessageDingDto> result = SsMessageDingConvert.INSTANCE.convert(mapper.list(query));
        for (SsMessageDingDto dto : result) {
            if (dto.getWebhook() != null) {
                dto.setWebhook(SECRET_MASK);
            }
            if (dto.getSecret() != null) {
                dto.setSecret(SECRET_MASK);
            }
        }
        return result;
    }

    @Override
    public int deleteMultiple(ArrayList<String> idList) {
        return mapper.deleteMultiple(idList);
    }

    @Override
    public int deleteByID(SsQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsMessageDingDto ssMessageDingDto) {
        SsMessageDing entity = SsMessageDingConvert.INSTANCE.convert(ssMessageDingDto);
        if (entity.getId() != null) {
            SsMessageDing existing = mapper.selectById(entity.getId());
            if (existing != null) {
                if (entity.getWebhook() == null || SECRET_MASK.equals(entity.getWebhook())) {
                    entity.setWebhook(existing.getWebhook());
                }
                if (entity.getSecret() == null || SECRET_MASK.equals(entity.getSecret())) {
                    entity.setSecret(existing.getSecret());
                }
            }
        }
        return mapper.updateById(entity);
    }

    @Override
    public int insert(SsMessageDingDto ssMessageDingDto) {
        return mapper.insert(SsMessageDingConvert.INSTANCE.convert(ssMessageDingDto));
    }
}
