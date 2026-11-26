package com.bixww.ss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.mapper.SsBasinRainStationWeightMapper;
import com.bixww.ss.model.SsBasinRainStationWeight;
import com.bixww.ss.query.SsBasinRainStationWeightQuery;
import com.bixww.ss.service.SsBasinRainStationWeightService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SsBasinRainStationWeightServiceImpl implements SsBasinRainStationWeightService {

    @Resource
    private SsBasinRainStationWeightMapper mapper;

    @Override
    public int insert(SsBasinRainStationWeightQuery query) {
        SsBasinRainStationWeight weight = new SsBasinRainStationWeight();
        BeanUtils.copyProperties(query, weight);
        weight.setId(StringUtils.hasText(query.getId()) ? query.getId() : genId());
        if (!StringUtils.hasText(weight.getWeightType())) {
            weight.setWeightType("THIESSEN");
        }
        LocalDateTime now = LocalDateTime.now();
        weight.setCreateTime(now);
        weight.setUpdateTime(now);
        return mapper.insert(weight);
    }

    @Override
    public int delete(String id) {
        return mapper.deleteById(id);
    }

    @Override
    public int deleteMultiple(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return 0;
        }
        return mapper.deleteBatchIds(ids);
    }

    @Override
    public int update(SsBasinRainStationWeightQuery query) {
        if (!StringUtils.hasText(query.getId())) {
            return 0;
        }
        SsBasinRainStationWeight weight = new SsBasinRainStationWeight();
        BeanUtils.copyProperties(query, weight);
        weight.setUpdateTime(LocalDateTime.now());
        return mapper.updateById(weight);
    }

    @Override
    public List<SsBasinRainStationWeight> list(SsBasinRainStationWeightQuery query) {
        LambdaQueryWrapper<SsBasinRainStationWeight> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(query.getId()), SsBasinRainStationWeight::getId, query.getId())
                .eq(StringUtils.hasText(query.getBasinId()), SsBasinRainStationWeight::getBasinId, query.getBasinId())
                .eq(StringUtils.hasText(query.getStcd()), SsBasinRainStationWeight::getStcd, query.getStcd())
                .eq(StringUtils.hasText(query.getWeightType()), SsBasinRainStationWeight::getWeightType, query.getWeightType())
                .orderByAsc(SsBasinRainStationWeight::getBasinId)
                .orderByAsc(SsBasinRainStationWeight::getStcd);
        return mapper.selectList(wrapper);
    }

    @Override
    public SsBasinRainStationWeight detail(String id) {
        return mapper.selectById(id);
    }

    private String genId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
