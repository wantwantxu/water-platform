package com.bixww.threshold.service.impl;

import com.bixww.threshold.mapper.SsRelConfigWarnNotifyRuleMapper;
import com.bixww.threshold.model.SsRelConfigWarnNotifyRule;
import com.bixww.threshold.service.SsRelConfigWarnNotifyRuleService;
import com.bixww.xcommon.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SsRelConfigWarnNotifyRuleServiceImpl implements SsRelConfigWarnNotifyRuleService {
    @Autowired
    private SsRelConfigWarnNotifyRuleMapper mapper;

    @Override
    public SsRelConfigWarnNotifyRule getById(Integer id) {
        return mapper.selectById(id);
    }

    @Override
    public List<SsRelConfigWarnNotifyRule> list() {
        return mapper.list(null,null);
    }

    @Override
    public SsRelConfigWarnNotifyRule list(Integer configWarnId, Integer notifyRuleId) {
        List<SsRelConfigWarnNotifyRule> list = mapper.list(configWarnId, notifyRuleId);
        if(CollectionUtils.isNotEmpty(list)) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public List<Integer> listRuleIdByConfigWarnId(Integer configWarnId) {
        List<SsRelConfigWarnNotifyRule> list = mapper.list(configWarnId, null);
        if (CollectionUtils.isNotEmpty(list)) {
            // 提取所有 notifyruleId 并返回 List
            return list.stream()
                    .map(SsRelConfigWarnNotifyRule::getNotifyruleId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();  // 如果列表为空，返回空集合而不是null
    }


    @Override
    public void save(SsRelConfigWarnNotifyRule notification) {
        mapper.insert(notification);
    }

    @Override
    public void save(List<SsRelConfigWarnNotifyRule> list) {

    }

    @Override
    public int deleteById(Integer id) {
        return mapper.deleteById(id);
    }

    @Override
    public int deleteByConfigWarnId(Integer configWarnId) {
        return mapper.deleteByConfigWarnId(configWarnId);
    }
}
