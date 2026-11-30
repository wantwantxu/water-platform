package com.bixww.ss.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.mapper.SsConfigMapBaseLayerMapper;
import com.bixww.ss.model.SsConfigMapBaseLayer;
import com.bixww.ss.query.SsConfigMapBaseLayerQuery;
import com.bixww.ss.service.SsConfigMapBaseLayerService;
import com.bixww.auth.sys.mapper.SysSystemMapper;
import com.bixww.auth.sys.model.SysSystem;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SsConfigMapBaseLayerServiceImpl implements SsConfigMapBaseLayerService {

    @Resource
    private SsConfigMapBaseLayerMapper mapper;

    @Resource
    private SysSystemMapper sysSystemMapper;

    @Override
    public int save(SsConfigMapBaseLayerQuery query) {
        SsConfigMapBaseLayer model = new SsConfigMapBaseLayer();
        BeanUtils.copyProperties(query, model);
        return mapper.insert(model);
    }

    @Override
    public int update(SsConfigMapBaseLayerQuery query) {
        SsConfigMapBaseLayer model = new SsConfigMapBaseLayer();
        BeanUtils.copyProperties(query, model);
        return mapper.updateById(model);
    }

    @Override
    public int delete(BigDecimal id) {
        return mapper.deleteById(id);
    }

    @Override
    public int deleteMultiple(BigDecimal[] ids) {
        return mapper.deleteBatchIds(Arrays.asList(ids));
    }

    @Override
    public List<SsConfigMapBaseLayer> list(SsConfigMapBaseLayerQuery query) {
        LambdaQueryWrapper<SsConfigMapBaseLayer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(query.getName()), SsConfigMapBaseLayer::getName, query.getName());
        queryWrapper.eq(StringUtils.isNotBlank(query.getType()), SsConfigMapBaseLayer::getType, query.getType());
        queryWrapper.eq(StringUtils.isNotBlank(query.getSysId()), SsConfigMapBaseLayer::getSysId, query.getSysId());
        queryWrapper.orderByAsc(SsConfigMapBaseLayer::getSort);
        queryWrapper.orderByDesc(SsConfigMapBaseLayer::getId);
        List<SsConfigMapBaseLayer> list = mapper.selectList(queryWrapper);
        fillSysName(list);
        return list;
    }

    /**
     * 填充底图的系统名称
     */
    private void fillSysName(List<SsConfigMapBaseLayer> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<SysSystem> systems = sysSystemMapper.selectList(null);
        Map<String, String> sysNameMap = new HashMap<>();
        for (SysSystem system : systems) {
            if (system.getId() != null) {
                sysNameMap.put(system.getId(), system.getName());
            }
        }
        for (SsConfigMapBaseLayer item : list) {
            if (item.getSysId() != null && item.getSysName() == null) {
                item.setSysName(sysNameMap.get(item.getSysId()));
            }
        }
    }
}
