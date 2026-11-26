package com.bixww.forecast.pa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.forecast.pa.mapper.SsPaPartitionMapper;
import com.bixww.forecast.pa.model.SsPaPartition;
import com.bixww.forecast.pa.service.SsPaPartitionService;
import com.bixww.forecast.pa.service.SsPaPlanParamsService;
import com.bixww.forecast.pa.service.SsPaValueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class SsPaPartitionServiceImpl implements SsPaPartitionService {

    @Autowired
    private SsPaPartitionMapper mapper;
    @Autowired
    private SsPaPlanParamsService ssPaPlanParamsService;
    @Autowired
    private SsPaValueService ssPaValueService;

    @Override
    public List<SsPaPartition> listByPlanId(Integer planId) {
        LambdaQueryWrapper<SsPaPartition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SsPaPartition::getPlanId, planId);
        return mapper.selectList(queryWrapper);
    }

    @Override
    public Integer insert(SsPaPartition ssPaPartition) {
        return mapper.insert(ssPaPartition);
    }

    @Override
    @Transactional
    public int delete(SsPaPartition ssPaPartition) {
        Integer partitionId = ssPaPartition.getId();
        int row = mapper.deleteById(ssPaPartition);
        if(row >= 0){
            row += ssPaPlanParamsService.deleteByPartitionId(partitionId);
            row += ssPaValueService.deleteByPartitionId(partitionId);
        }
        return row;
    }

    @Override
    public int deleteByPlanId(Integer planId) {
        LambdaQueryWrapper<SsPaPartition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SsPaPartition::getPlanId, planId);
        return mapper.delete(queryWrapper);
    }

    @Override
    public Integer update(SsPaPartition ssPaPartition) {
        return mapper.updateById(ssPaPartition);
    }
}
