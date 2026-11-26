package com.bixww.forecast.objects.service.impl;

import com.bixww.forecast.objects.mapper.SsFcstModelParamsMapper;
import com.bixww.forecast.objects.model.SsFcstModelParams;
import com.bixww.forecast.objects.service.SsFcstModelParamsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsFcstModelParamsServiceImpl implements SsFcstModelParamsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SsFcstModelParamsServiceImpl.class);
    @Autowired
    private SsFcstModelParamsMapper mapper;

    @Override
    public List<SsFcstModelParams> list(Integer modelId) {
        List<SsFcstModelParams> list = mapper.list(modelId);
        return list;
    }

    @Override
    public int save(SsFcstModelParams ssFcstModelParams) {
        validateModelParams(ssFcstModelParams, false);
        return mapper.insert(ssFcstModelParams);
    }

    @Override
    public int update(SsFcstModelParams ssFcstModelParams) {
        validateModelParams(ssFcstModelParams, true);
        return mapper.updateById(ssFcstModelParams);
    }

    @Override
    public int remove(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        return mapper.deleteById(id);
    }

    private void validateModelParams(SsFcstModelParams ssFcstModelParams, boolean validateId) {
        if (ssFcstModelParams == null) {
            throw new IllegalArgumentException("模型参数不能为空");
        }
        if (validateId && ssFcstModelParams.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        if (ssFcstModelParams.getModelId() == null) {
            throw new IllegalArgumentException("模型ID不能为空");
        }
        if (ssFcstModelParams.getParamsName() == null || ssFcstModelParams.getParamsName().trim().isEmpty()) {
            throw new IllegalArgumentException("模型参数名称不能为空");
        }
        if (ssFcstModelParams.getInitValue() == null) {
            throw new IllegalArgumentException("模型参数值不能为空");
        }
    }
}
