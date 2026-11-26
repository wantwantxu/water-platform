package com.bixww.forecast.pa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.forecast.pa.mapper.*;
import com.bixww.forecast.pa.model.*;
import com.bixww.forecast.pa.query.SsPaPlanQuery;
import com.bixww.forecast.pa.service.SsPaPlanParamsService;
import com.bixww.forecast.pa.service.SsPaPlanService;
import com.bixww.forecast.pa.service.SsPaPartitionService;
import com.bixww.forecast.pa.service.SsPaValueService;
import com.bixww.xcommon.vo.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SsPaPlanServiceImpl implements SsPaPlanService {

    @Autowired
    private SsPaPlanMapper mapper;
    @Autowired
    private SsPaPlanParamsService ssPaPlanParamsService;
    @Autowired
    private SsPaPartitionService ssPaPartitionService;
    @Autowired
    private SsPaValueService ssPaValueService;

    @Override
    public SsPaPlan getEqName(String planName) {
        return mapper.selectOne(new LambdaQueryWrapper<SsPaPlan>().eq(SsPaPlan::getPlanName, planName));
    }

    @Override
    public List<SsPaPlan> listByBasinId(String basinId) {
        return mapper.selectList(new LambdaQueryWrapper<SsPaPlan>().eq(SsPaPlan::getBasinId, basinId));
    }

    @Override
    public List<SsPaPlan> list(SsPaPlanQuery query) {
        return mapper.list(query);
    }

    @Override
    public Page<SsPaPlan> list(Page<SsPaPlan> page, SsPaPlanQuery query) {
        return mapper.list(page, query);
    }

    @Override
    public Integer update(SsPaPlan ssPaPlan) {
        return mapper.updateById(ssPaPlan);
    }

    @Override
    public Integer insert(SsPaPlan ssPaPlan) {
        return mapper.insert(ssPaPlan);
    }

    @Override
    public int delete(SsPaPlan ssPaPlan) {
        return mapper.deleteById(ssPaPlan.getId());
    }

    @Override
    @Transactional
    public int deleteWithCascade(Integer planId) {
        int row = mapper.deleteById(planId);
        if (row > 0) {
            //将方案下的分区删除
            row += ssPaPartitionService.deleteByPlanId(planId);
            //将方案下的测站删除
            row += ssPaPlanParamsService.deleteByPlanId(planId);
            //将方案下的Pa值记录删除
            row += ssPaValueService.deleteByPlanId(planId);
        }
        return row;
    }
}
