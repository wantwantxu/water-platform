package com.bixww.forecast.updown.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.updown.model.SsFcstUpdownRelation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface SsFcstUpdownRelationMapper extends BaseMapper<SsFcstUpdownRelation> {

    /**
     * 查询某下游测站的所有上游关系（每个上游取最新一条配置）。
     */
    default List<SsFcstUpdownRelation> listLatestByDownStcd(String downStcd) {
        List<SsFcstUpdownRelation> list = selectList(new LambdaQueryWrapper<SsFcstUpdownRelation>()
                .eq(SsFcstUpdownRelation::getDownStcd, downStcd)
                .orderByDesc(SsFcstUpdownRelation::getId));
        Map<String, SsFcstUpdownRelation> latestByUpStcd = new LinkedHashMap<>();
        for (SsFcstUpdownRelation item : list) {
            latestByUpStcd.putIfAbsent(item.getUpStcd(), item);
        }
        return latestByUpStcd.values().stream().collect(Collectors.toList());
    }
}
