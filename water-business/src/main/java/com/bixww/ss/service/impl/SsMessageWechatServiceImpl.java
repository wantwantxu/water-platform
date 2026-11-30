package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessageWechatConvert;
import com.bixww.ss.dto.SsMessageWechatDto;
import com.bixww.ss.mapper.SsMessageWechatMapper;
import com.bixww.ss.model.SsMessageWechat;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageWechatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsMessageWechatServiceImpl implements SsMessageWechatService {

    private static final String SECRET_MASK = "******";

    @Autowired
    private SsMessageWechatMapper mapper;


    @Override
    public List<SsMessageWechatDto> list(SsQuery query) {
        List<SsMessageWechatDto> result = SsMessageWechatConvert.INSTANCE.convert(mapper.list(query));
        for (SsMessageWechatDto dto : result) {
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
    public int update(SsMessageWechatDto ssMessageWechatDto) {
        SsMessageWechat entity = SsMessageWechatConvert.INSTANCE.convert(ssMessageWechatDto);
        if (entity.getId() != null && (entity.getSecret() == null || SECRET_MASK.equals(entity.getSecret()))) {
            SsMessageWechat existing = mapper.selectById(entity.getId());
            if (existing != null) {
                entity.setSecret(existing.getSecret());
            }
        }
        return mapper.updateById(entity);
    }

    @Override
    public int insert(SsMessageWechatDto ssMessageWechatDto) {
        return mapper.insert(SsMessageWechatConvert.INSTANCE.convert(ssMessageWechatDto));
    }
}
