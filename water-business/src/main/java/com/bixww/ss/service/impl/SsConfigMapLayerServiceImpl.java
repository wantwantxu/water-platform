package com.bixww.ss.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.mapper.SsConfigMapLayerMapper;
import com.bixww.ss.model.SsConfigMapLayer;
import com.bixww.ss.query.SsConfigMapLayerQuery;
import com.bixww.ss.service.SsConfigMapLayerService;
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
public class SsConfigMapLayerServiceImpl implements SsConfigMapLayerService {

    @Resource
    private SsConfigMapLayerMapper mapper;

    @Resource
    private SysSystemMapper sysSystemMapper;

    @Override
    public int save(SsConfigMapLayerQuery query) {
        SsConfigMapLayer model = new SsConfigMapLayer();
        BeanUtils.copyProperties(query, model);
        return mapper.insert(model);
    }

    @Override
    public int update(SsConfigMapLayerQuery query) {
        SsConfigMapLayer model = new SsConfigMapLayer();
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
    public List<SsConfigMapLayer> list(SsConfigMapLayerQuery query) {
        LambdaQueryWrapper<SsConfigMapLayer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(query.getLayerCode()), SsConfigMapLayer::getLayerCode, query.getLayerCode());
        queryWrapper.like(StringUtils.isNotBlank(query.getLayerName()), SsConfigMapLayer::getLayerName, query.getLayerName());
        queryWrapper.eq(StringUtils.isNotBlank(query.getLayerType()), SsConfigMapLayer::getLayerType, query.getLayerType());
        queryWrapper.eq(StringUtils.isNotBlank(query.getSysId()), SsConfigMapLayer::getSysId, query.getSysId());
        queryWrapper.orderByAsc(SsConfigMapLayer::getLayerCode);
        queryWrapper.orderByDesc(SsConfigMapLayer::getId);
        List<SsConfigMapLayer> list = mapper.selectList(queryWrapper);
        fillSysName(list);
        return list;
    }

    /**
     * 填充图层的系统名称
     */
    private void fillSysName(List<SsConfigMapLayer> list) {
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
        for (SsConfigMapLayer item : list) {
            if (item.getSysId() != null && item.getSysName() == null) {
                item.setSysName(sysNameMap.get(item.getSysId()));
            }
        }
    }
}
