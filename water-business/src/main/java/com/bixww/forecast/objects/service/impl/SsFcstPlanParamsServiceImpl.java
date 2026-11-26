package com.bixww.forecast.objects.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.objects.config.ForecastModelParam;
import com.bixww.forecast.objects.mapper.SsFcstModelParamsMapper;
import com.bixww.forecast.objects.mapper.SsFcstPlanParamsMapper;
import com.bixww.forecast.objects.model.SsFcstModelParams;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.objects.service.SsFcstPlanParamsService;
import com.bixww.xcommon.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SsFcstPlanParamsServiceImpl implements SsFcstPlanParamsService {
    private static final Logger log = LoggerFactory.getLogger(SsFcstPlanParamsServiceImpl.class);
    @Autowired
    private SsFcstPlanParamsMapper mapper;
    @Autowired
    private SsFcstModelParamsMapper modelParamsMapper;

    @Override
    public List<SsFcstPlanParams> list(Integer modelId) {
        return mapper.list(null, modelId);
    }

    @Override
    public List<SsFcstPlanParams> list(Integer planId, Integer modelId) {
        List<SsFcstPlanParams> list = mapper.list(planId, modelId);
        if(CollectionUtils.isEmpty(list)){
            //如果没有配置模型参数，则加载默认的初始化参数
            List<SsFcstModelParams> modelParams = modelParamsMapper.list(modelId);
            list = modelParams.stream().map(mp -> {
                SsFcstPlanParams pp = new SsFcstPlanParams();
                pp.setPlanId(planId);
                pp.setModelId(modelId);
                pp.setParamsName(mp.getParamsName());
                pp.setParamsValue(String.valueOf(mp.getInitValue()));
                return pp;
            }).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public int delete(Integer planId, Integer modelId) {
        return mapper.delete(new QueryWrapper<SsFcstPlanParams>().eq("plan_id", planId).eq("model_id", modelId));
    }

    @Override
    public int save(SsFcstPlanParams ssFcstPlanParams) {
        return mapper.insert(ssFcstPlanParams);
    }

    @Override
    public int save(List<SsFcstPlanParams> list) {
        int result = 0;
        for(SsFcstPlanParams ssFcstPlanParams: list){
            result += save(ssFcstPlanParams);
        }
        return result;
    }

    @Override
    public int update(SsFcstPlanParams ssFcstPlanParams) {
        if (ssFcstPlanParams == null) {
            throw new IllegalArgumentException("方案参数不能为空");
        }
        if (ssFcstPlanParams.getId() == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        return mapper.updateById(ssFcstPlanParams);
    }

    @Override
    public int remove(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("ID不能为空");
        }
        return mapper.deleteById(id);
    }
}
