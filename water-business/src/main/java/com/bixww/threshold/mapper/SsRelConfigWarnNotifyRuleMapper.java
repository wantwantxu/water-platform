 package com.bixww.threshold.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.threshold.model.SsRelConfigWarnNotifyRule;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SsRelConfigWarnNotifyRuleMapper extends BaseMapper<SsRelConfigWarnNotifyRule> {

    default List<SsRelConfigWarnNotifyRule> list(Integer configWarnId, Integer notifyRuleId) {
        return selectList(new QueryWrapperX<SsRelConfigWarnNotifyRule>()
                .eqIfPresent("configwarn_id", configWarnId)
                .eqIfPresent("notifyrule_id", notifyRuleId)
        );
    }


    default int deleteByConfigWarnId(Integer configWarnId) {
        return delete(new QueryWrapperX<SsRelConfigWarnNotifyRule>().eq("configwarn_id", configWarnId));
    }

}
