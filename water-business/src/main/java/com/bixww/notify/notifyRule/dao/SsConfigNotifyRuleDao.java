package com.bixww.notify.notifyRule.dao;

import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleAndRouteDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsConfigNotifyRuleDao {
    /**
     * 根据规则ID,得到关联的通知方式，通知人员标签
     */
    List<ConfigNotifyRuleAndRouteDTO> listRelRoute(@Param("ruleIds") List<Integer> ruleIds, @Param("targetType") String targetType);
}
