package com.bixww.ss.service.impl;

import com.bixww.ss.convert.SsMessageMailConvert;
import com.bixww.ss.dto.SsMessageMailDto;
import com.bixww.ss.mapper.SsMessageMailMapper;
import com.bixww.ss.model.SsMessageMail;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageMailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsMessageMailServiceImpl implements SsMessageMailService {

    private static final String PASSWORD_MASK = "******";

    @Autowired
    private SsMessageMailMapper mapper;

    @Override
    public List<SsMessageMailDto> list(SsQuery query) {
        List<SsMessageMailDto> result = SsMessageMailConvert.INSTANCE.convert(mapper.list(query));
        for (SsMessageMailDto dto : result) {
            if (dto.getPassword() != null) {
                dto.setPassword(PASSWORD_MASK);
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
    public int update(SsMessageMailDto ssMessageMailDto) {
        SsMessageMail entity = SsMessageMailConvert.INSTANCE.convert(ssMessageMailDto);
        if (entity.getId() != null && (entity.getPassword() == null || PASSWORD_MASK.equals(entity.getPassword()))) {
            SsMessageMail existing = mapper.selectById(entity.getId());
            if (existing != null) {
                entity.setPassword(existing.getPassword());
            }
        }
        return mapper.updateById(entity);
    }

    @Override
    public int insert(SsMessageMailDto ssMessageMailDto) {
        return mapper.insert(SsMessageMailConvert.INSTANCE.convert(ssMessageMailDto));
    }
}
