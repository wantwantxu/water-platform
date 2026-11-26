package com.bixww.threshold.service.impl;

import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.threshold.model.*;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.dao.SsConfigWarnDao;
import com.bixww.threshold.mapper.SsConfigWarnMapper;
import com.bixww.threshold.service.SsRelConfigWarnNotifyRuleService;
import com.bixww.duty.config.ConfigStatusEnum;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.query.ConfigWarnQuery;
import com.bixww.xcommon.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class SsConfigWarnServiceImpl implements SsConfigWarnService {

    @Autowired
    private SsConfigWarnMapper mapper;
    @Autowired
    private SsConfigWarnDao dao;
    @Autowired
    private SsRelConfigWarnNotifyRuleService relConfigWarnNotifyRuleService;

    @Override
    public SsConfigWarn getByStcdAndWarnType(String stcd, String warnType) {
        ConfigWarnQuery configWarnQuery = new ConfigWarnQuery();
        configWarnQuery.setStcd(stcd);
        configWarnQuery.setWarnType(warnType);
        List<SsConfigWarn> list = mapper.list(configWarnQuery);
        if(CollectionUtils.isNotEmpty(list)){
            return list.get(0);
        }
        return null;
    }

    @Override
    public SsConfigWarn getByStcdAndWarnTypeAndDuration(String stcd, String warnType, Integer duration) {
        // 判存查询不限 status：已停用配置也要命中，避免保存时误走插入分支撞唯一约束
        return mapper.getByUniqueKey(stcd, warnType, duration);
    }

    @Override
    public SsConfigWarn getById(Integer id) {
        return mapper.selectById(id);
    }

    @Override
    public List<ConfigWarnDTO> listRelNotify(List<String> dataTypeList) {
        return dao.listRelNotify(dataTypeList, null);
    }

    @Override
    public List<ConfigWarnDTO> listRelNotify(List<String> dataTypeList, ConfigWarnQuery configWarnQuery) {
        return dao.listRelNotify(dataTypeList, configWarnQuery);
    }

    @Override
    public List<SsConfigWarn> list(List<String> dataTypeList) {
        return mapper.list(dataTypeList);
    }

    @Override
    public List<SsConfigWarn> list(ConfigWarnQuery configWarnQuery) {
        return mapper.list(configWarnQuery);
    }

    @Override
    public int save(SsConfigWarn config) {
        return mapper.insert(config);
    }

    @Override
    @Transactional
    public int saveAll(List<ConfigWarnDTO> list) {
        int count = 0;
        for(ConfigWarnDTO configWarnDTO : list) {
            String stcd = configWarnDTO.getStcd();
            String warnType = configWarnDTO.getWarnType();
            SsConfigWarn exists = getByStcdAndWarnTypeAndDuration(stcd, warnType, configWarnDTO.getDuration());

            if (shouldDeleteByEmptyThreshold(configWarnDTO)) {
                count += deleteConfigWithRelation(exists);
                continue;
            }

            SsConfigWarn config = new SsConfigWarn();
            config.setStcd(stcd);
            config.setStnm(configWarnDTO.getStnm());
            config.setDuration(configWarnDTO.getDuration());
            config.setCreateTime(new Date());
            config.setStatus(ConfigStatusEnum.ENABLED.getCode());
            config.setWarnName(configWarnDTO.getWarnName());
            config.setWarnType(warnType);
            config.setThresholdMin(configWarnDTO.getThresholdMin());
            config.setThresholdMax(configWarnDTO.getThresholdMax());

            if(null != exists) {
                continue;
            }
            count += save(config);

            // 关联配置与通知的规则
            SsRelConfigWarnNotifyRule ssRelConfigWarnNotifyRule = new SsRelConfigWarnNotifyRule();
            ssRelConfigWarnNotifyRule.setConfigwarnId(config.getId());
            ssRelConfigWarnNotifyRule.setNotifyruleId(configWarnDTO.getNotifyRuleId());
            relConfigWarnNotifyRuleService.save(ssRelConfigWarnNotifyRule);
        }
        return count;
    }


    @Override
    @Transactional
    public int save(List<SsConfigWarn> list) {
        int count = 0;
        for(SsConfigWarn ssConfigWarn : list) {
            count += mapper.insert(ssConfigWarn);
        }
        return count;
    }

    @Override
    @Transactional
    public int updateAll(List<ConfigWarnDTO> list) {
        int count = 0;
        for(ConfigWarnDTO configWarnDTO : list) {
            String stcd = configWarnDTO.getStcd();
            String warnType = configWarnDTO.getWarnType();
            SsConfigWarn config = getByStcdAndWarnTypeAndDuration(stcd, warnType, configWarnDTO.getDuration());
            if (shouldDeleteByEmptyThreshold(configWarnDTO)) {
                count += deleteConfigWithRelation(config);
                continue;
            }
            if(null == config) {
                SsConfigWarn newConfig = new SsConfigWarn();
                newConfig.setStcd(stcd);
                newConfig.setStnm(configWarnDTO.getStnm());
                newConfig.setDuration(configWarnDTO.getDuration());
                newConfig.setCreateTime(new Date());
                newConfig.setStatus(ConfigStatusEnum.ENABLED.getCode());
                newConfig.setWarnName(configWarnDTO.getWarnName());
                newConfig.setWarnType(warnType);
                newConfig.setThresholdMin(configWarnDTO.getThresholdMin());
                newConfig.setThresholdMax(configWarnDTO.getThresholdMax());
                count += mapper.insert(newConfig);

                SsRelConfigWarnNotifyRule rel = new SsRelConfigWarnNotifyRule();
                rel.setConfigwarnId(newConfig.getId());
                rel.setNotifyruleId(configWarnDTO.getNotifyRuleId());
                relConfigWarnNotifyRuleService.save(rel);
                continue;
            }
            config.setStcd(configWarnDTO.getStcd());
            config.setStnm(configWarnDTO.getStnm());
            config.setDuration(configWarnDTO.getDuration());
            config.setCreateTime(new Date());
            config.setStatus(ConfigStatusEnum.ENABLED.getCode());
            config.setWarnName(configWarnDTO.getWarnName());
            config.setWarnType(configWarnDTO.getWarnType());
            config.setThresholdMin(configWarnDTO.getThresholdMin());
            config.setThresholdMax(configWarnDTO.getThresholdMax());
            count += mapper.updateById(config);

            // 仅在明确传入通知规则时重建关联，避免局部更新把已有规则清掉
            if (configWarnDTO.getNotifyRuleId() != null) {
                relConfigWarnNotifyRuleService.deleteByConfigWarnId(config.getId());
                SsRelConfigWarnNotifyRule ssRelConfigWarnNotifyRule = new SsRelConfigWarnNotifyRule();
                ssRelConfigWarnNotifyRule.setConfigwarnId(config.getId());
                ssRelConfigWarnNotifyRule.setNotifyruleId(configWarnDTO.getNotifyRuleId());
                relConfigWarnNotifyRuleService.save(ssRelConfigWarnNotifyRule);
            }
        }
        return count;
    }

    @Override
    public int delete(String stcd, List<String> warnType) {
        return mapper.deleteByStcdAndWarnType(stcd, warnType);
    }

    @Override
    public int updateStatus(String stcd, List<String> warnType, int status) {
        return mapper.updateStatusByStcdAndWarnType(stcd, warnType, status);
    }

    private int deleteConfigWithRelation(SsConfigWarn config) {
        if (config == null || config.getId() == null) {
            return 0;
        }
        relConfigWarnNotifyRuleService.deleteByConfigWarnId(config.getId());
        return mapper.deleteById(config.getId());
    }

    private boolean shouldDeleteByEmptyThreshold(ConfigWarnDTO dto) {
        if (dto == null) {
            return false;
        }
        if (isNoThresholdWarnType(dto.getWarnType())) {
            return false;
        }
        return dto.getThresholdMin() == null && dto.getThresholdMax() == null;
    }

    private boolean isNoThresholdWarnType(String warnType) {
        if (warnType == null) {
            return false;
        }
        // 段制/平安报以 duration 表达配置，不走阈值空删
        return WarnType.Type.HEARTBEAT_MISSING.getCode().equalsIgnoreCase(warnType)
                || WarnType.Type.PERIODIC_MISSING.getCode().equalsIgnoreCase(warnType);
    }
}
