package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsRuleAct;
import com.bixww.ss.query.SsRuleActQuery;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsRuleActMapper extends BaseMapper<SsRuleAct> {

    default List<SsRuleAct> list(SsRuleActQuery query) {
        String stcd = query.getStcd();
        QueryWrapper<SsRuleAct> queryWrapper = new QueryWrapper<SsRuleAct>().eq(StringUtils.isNotBlank(stcd),"stcd", stcd).orderByAsc("priority");
        if (StringUtils.isNotBlank(query.getStnm())) {
            queryWrapper.like("stnm", query.getStnm());
        }
        return selectList(queryWrapper);
    }

    //查询去重stnm
    default List<SsRuleAct> listStnm(SsRuleActQuery queryParam){
        QueryWrapper<SsRuleAct>  qw  = new QueryWrapper<>();
        qw.select("DISTINCT stnm");
        return selectList(qw);
    }
}
