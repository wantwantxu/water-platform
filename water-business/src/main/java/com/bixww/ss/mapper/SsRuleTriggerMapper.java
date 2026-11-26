package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsRuleTrigger;

public interface SsRuleTriggerMapper extends BaseMapper<SsRuleTrigger> {
    default SsRuleTrigger get(String id) {
        return selectById(id);
    }
}
