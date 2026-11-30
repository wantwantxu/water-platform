package com.bixww.iot.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.iot.dto.SsIotThingModelDTO;
import com.bixww.iot.mapper.SsIotThingEventMapper;
import com.bixww.iot.mapper.SsIotThingModelMapper;
import com.bixww.iot.mapper.SsIotThingPropertyMapper;
import com.bixww.iot.mapper.SsIotThingServiceDefMapper;
import com.bixww.iot.model.SsIotThingEvent;
import com.bixww.iot.model.SsIotThingModel;
import com.bixww.iot.model.SsIotThingProperty;
import com.bixww.iot.model.SsIotThingServiceDef;
import com.bixww.iot.query.SsIotThingModelQuery;
import com.bixww.iot.service.SsIotThingModelService;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 物模型 Service 实现。
 */
@Service
public class SsIotThingModelServiceImpl implements SsIotThingModelService {

    @Resource
    private SsIotThingModelMapper modelMapper;

    @Resource
    private SsIotThingPropertyMapper propertyMapper;

    @Resource
    private SsIotThingEventMapper eventMapper;

    @Resource
    private SsIotThingServiceDefMapper serviceDefMapper;

    /** 取当前登录用户名，取不到返回 null */
    private String currentUsername() {
        try {
            com.bixww.auth.core.service.OauthUser user = SecurityUtils.getUser();
            return user == null ? null : user.getUsername();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public IPage<SsIotThingModel> listPage(SsIotThingModelQuery query) {
        QueryWrapper<SsIotThingModel> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(query.getModelCode()), "model_code", query.getModelCode());
        queryWrapper.like(StringUtils.isNotBlank(query.getModelName()), "model_name", query.getModelName());
        queryWrapper.like(StringUtils.isNotBlank(query.getProductKey()), "product_key", query.getProductKey());
        queryWrapper.eq(StringUtils.isNotBlank(query.getCategory()), "category", query.getCategory());
        queryWrapper.orderByDesc("update_time");
        IPage<SsIotThingModel> page = new Page<>(query.getCurrent(), query.getSize());
        return modelMapper.selectPage(page, queryWrapper);
    }

    @Override
    public int save(SsIotThingModelQuery query) {
        SsIotThingModel model = new SsIotThingModel();
        BeanUtils.copyProperties(query, model);
        Date now = new Date();
        model.setCreateTime(now);
        model.setUpdateTime(now);
        model.setCreateBy(currentUsername());
        model.setUpdateBy(currentUsername());
        return modelMapper.insert(model);
    }

    @Override
    public int update(SsIotThingModelQuery query) {
        SsIotThingModel model = new SsIotThingModel();
        BeanUtils.copyProperties(query, model);
        model.setUpdateTime(new Date());
        model.setUpdateBy(currentUsername());
        return modelMapper.updateById(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(BigDecimal id) {
        // 先级联删除子表
        deleteChildren(id);
        return modelMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMultiple(BigDecimal[] ids) {
        for (BigDecimal id : ids) {
            deleteChildren(id);
        }
        return modelMapper.deleteBatchIds(Arrays.asList(ids));
    }

    @Override
    public List<SsIotThingModel> listAll() {
        return modelMapper.selectList(new LambdaQueryWrapper<SsIotThingModel>()
                .orderByAsc(SsIotThingModel::getModelCode));
    }

    @Override
    public SsIotThingModelDTO getDetail(BigDecimal modelId) {
        SsIotThingModel model = modelMapper.selectById(modelId);
        if (model == null) {
            return null;
        }
        SsIotThingModelDTO dto = new SsIotThingModelDTO();
        BeanUtils.copyProperties(model, dto);

        LambdaQueryWrapper<SsIotThingProperty> propWrapper = new LambdaQueryWrapper<>();
        propWrapper.eq(SsIotThingProperty::getModelId, modelId).orderByAsc(SsIotThingProperty::getSort);
        dto.setProperties(propertyMapper.selectList(propWrapper));

        LambdaQueryWrapper<SsIotThingEvent> evtWrapper = new LambdaQueryWrapper<>();
        evtWrapper.eq(SsIotThingEvent::getModelId, modelId).orderByAsc(SsIotThingEvent::getSort);
        dto.setEvents(eventMapper.selectList(evtWrapper));

        LambdaQueryWrapper<SsIotThingServiceDef> srvWrapper = new LambdaQueryWrapper<>();
        srvWrapper.eq(SsIotThingServiceDef::getModelId, modelId).orderByAsc(SsIotThingServiceDef::getSort);
        dto.setServices(serviceDefMapper.selectList(srvWrapper));

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveDetail(SsIotThingModelDTO dto) {
        // 1. 更新主表
        SsIotThingModel model = new SsIotThingModel();
        BeanUtils.copyProperties(dto, model);
        model.setUpdateTime(new Date());
        model.setUpdateBy(currentUsername());
        int rows = modelMapper.updateById(model);

        BigDecimal modelId = dto.getId();
        if (modelId == null || rows <= 0) {
            throw new IllegalArgumentException("物模型不存在或更新失败");
        }
        // 2. 先删后插：子表整体替换
        deleteChildren(modelId);

        // 3. 插入属性
        if (dto.getProperties() != null) {
            for (SsIotThingProperty p : dto.getProperties()) {
                p.setId(null);
                p.setModelId(modelId);
                propertyMapper.insert(p);
            }
        }
        // 4. 插入事件
        if (dto.getEvents() != null) {
            for (SsIotThingEvent e : dto.getEvents()) {
                e.setId(null);
                e.setModelId(modelId);
                eventMapper.insert(e);
            }
        }
        // 5. 插入服务
        if (dto.getServices() != null) {
            for (SsIotThingServiceDef s : dto.getServices()) {
                s.setId(null);
                s.setModelId(modelId);
                serviceDefMapper.insert(s);
            }
        }
        return rows;
    }

    /** 级联删除某物模型下的全部子表数据 */
    private void deleteChildren(BigDecimal modelId) {
        propertyMapper.delete(new LambdaQueryWrapper<SsIotThingProperty>()
                .eq(SsIotThingProperty::getModelId, modelId));
        eventMapper.delete(new LambdaQueryWrapper<SsIotThingEvent>()
                .eq(SsIotThingEvent::getModelId, modelId));
        serviceDefMapper.delete(new LambdaQueryWrapper<SsIotThingServiceDef>()
                .eq(SsIotThingServiceDef::getModelId, modelId));
    }
}
