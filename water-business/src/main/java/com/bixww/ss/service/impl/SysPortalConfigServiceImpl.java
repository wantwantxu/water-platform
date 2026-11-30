package com.bixww.ss.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.mapper.SysPortalConfigMapper;
import com.bixww.ss.model.SysPortalConfig;
import com.bixww.ss.query.SysPortalConfigQuery;
import com.bixww.ss.service.SysPortalConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SysPortalConfigServiceImpl implements SysPortalConfigService {

    @Resource
    private SysPortalConfigMapper mapper;

    @Override
    public int save(SysPortalConfigQuery query) {
        SysPortalConfig model = new SysPortalConfig();
        BeanUtils.copyProperties(query, model);
        return mapper.insert(model);
    }

    @Override
    public int update(SysPortalConfigQuery query) {
        SysPortalConfig model = new SysPortalConfig();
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
    public List<SysPortalConfig> list(SysPortalConfigQuery query) {
        LambdaQueryWrapper<SysPortalConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(query.getSystemCode()), SysPortalConfig::getSystemCode, query.getSystemCode());
        queryWrapper.eq(StringUtils.isNotBlank(query.getConfigGroup()), SysPortalConfig::getConfigGroup, query.getConfigGroup());
        queryWrapper.like(StringUtils.isNotBlank(query.getConfigKey()), SysPortalConfig::getConfigKey, query.getConfigKey());
        queryWrapper.like(StringUtils.isNotBlank(query.getConfigName()), SysPortalConfig::getConfigName, query.getConfigName());
        queryWrapper.orderByAsc(SysPortalConfig::getSystemCode)
                .orderByAsc(SysPortalConfig::getConfigGroup)
                .orderByAsc(SysPortalConfig::getSort);
        return mapper.selectList(queryWrapper);
    }

    /**
     * 按系统编码取全部参数，返回 configKey → configValue 的映射。
     * 前端门户应用（如 hydrolink-ui）调用此接口一次性拿到该系统所有配置参数。
     */
    @Override
    public Map<String, String> getBySystem(String systemCode) {
        if (!StringUtils.isNotBlank(systemCode)) {
            return new LinkedHashMap<>();
        }
        LambdaQueryWrapper<SysPortalConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysPortalConfig::getSystemCode, systemCode);
        queryWrapper.orderByAsc(SysPortalConfig::getSort);
        List<SysPortalConfig> list = mapper.selectList(queryWrapper);
        // 用 LinkedHashMap 保持插入顺序（按 sort 排序）
        Map<String, String> result = new LinkedHashMap<>();
        if (list != null) {
            for (SysPortalConfig config : list) {
                result.put(config.getConfigKey(), config.getConfigValue());
            }
        }
        return result;
    }
}
