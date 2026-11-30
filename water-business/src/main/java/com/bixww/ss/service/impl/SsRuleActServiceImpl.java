package com.bixww.ss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.ss.convert.SsRuleActConvert;
import com.bixww.ss.dto.SsRuleActDto;
import com.bixww.ss.mapper.SsRuleActMapper;
import com.bixww.ss.model.SsRuleAct;
import com.bixww.ss.query.SsRuleActQuery;
import com.bixww.ss.service.SsRuleActService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class SsRuleActServiceImpl implements SsRuleActService {
    @Autowired
    private SsRuleActMapper mapper;

    @Override
    public List<SsRuleActDto> list(SsRuleActQuery query){
        List<SsRuleAct> list = mapper.list(query);
        return SsRuleActConvert.INSTANCE.convertDTO(list);
    }

    @Override
    public List<SsRuleActDto> listStnm(SsRuleActQuery queryParam) {
        List<SsRuleAct> list = mapper.listStnm(queryParam);
        return SsRuleActConvert.INSTANCE.convertDTO(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int save(SsRuleActDto ssRuleActDto) {
        SsRuleAct entity = SsRuleActConvert.INSTANCE.convert(ssRuleActDto);
        int n = mapper.insert(entity);
        saveChildren(entity, ssRuleActDto.getChildren());
        return n;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(SsRuleActDto ssRuleActDto) {
        SsRuleAct entity = SsRuleActConvert.INSTANCE.convert(ssRuleActDto);
        if (entity.getId() == null) {
            return 0;
        }
        Set<String> ids = collectDescendantIds(String.valueOf(entity.getId()), new LinkedHashSet<String>());
        if (!ids.isEmpty()) {
            mapper.deleteBatchIds(new ArrayList<>(ids));
        }
        return mapper.deleteById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(SsRuleActDto ssRuleActDto) {
        SsRuleAct entity = SsRuleActConvert.INSTANCE.convert(ssRuleActDto);
        if (entity.getId() != null && entity.getPid() != null) {
            String parentId = entity.getPid();
            if (Objects.equals(String.valueOf(entity.getId()), parentId)
                    || collectDescendantIds(String.valueOf(entity.getId()), new LinkedHashSet<String>()).contains(parentId)) {
                throw new IllegalArgumentException("父节点不能是自身或其子节点");
            }
        }
        int n = mapper.updateById(entity);
        if (entity.getId() != null && n > 0 && ssRuleActDto.getChildren() != null) {
            Set<String> ids = collectDescendantIds(String.valueOf(entity.getId()), new LinkedHashSet<String>());
            if (!ids.isEmpty()) {
                mapper.deleteBatchIds(new ArrayList<>(ids));
            }
            saveChildren(entity, ssRuleActDto.getChildren());
        }
        return n;
    }

    private void saveChildren(SsRuleAct parent, List<SsRuleActDto> children) {
        if (children == null || children.isEmpty()) {
            return;
        }
        for (SsRuleActDto childDto : children) {
            SsRuleAct child = SsRuleActConvert.INSTANCE.convert(childDto);
            child.setId(null);
            child.setPid(String.valueOf(parent.getId()));
            mapper.insert(child);
            saveChildren(child, childDto.getChildren());
        }
    }

    private Set<String> collectDescendantIds(String parentId, Set<String> ids) {
        List<SsRuleAct> children = mapper.selectList(new LambdaQueryWrapper<SsRuleAct>()
                .eq(SsRuleAct::getPid, parentId));
        for (SsRuleAct child : children) {
            if (child.getId() != null && ids.add(String.valueOf(child.getId()))) {
                collectDescendantIds(String.valueOf(child.getId()), ids);
            }
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMultiple(ArrayList<String> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        Set<String> ids = new LinkedHashSet<>();
        for (String id : list) {
            if (id != null) {
                ids.add(id);
                ids.addAll(collectDescendantIds(id, new LinkedHashSet<String>()));
            }
        }
        return ids.isEmpty() ? 0 : mapper.deleteBatchIds(new ArrayList<>(ids));
    }

}
