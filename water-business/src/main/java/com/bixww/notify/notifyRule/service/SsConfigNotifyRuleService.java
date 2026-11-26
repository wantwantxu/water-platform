package com.bixww.notify.notifyRule.service;

import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleAndRouteDTO;
import com.bixww.notify.notifyRule.model.SsConfigNotifyRule;
import com.bixww.notify.notifyRule.vo.ConfigNotifyRuleVO;

import java.util.List;

/**
 * 通知规则主表;(ss_config_notify_rule)表服务接口
 * @date : 2025-6-6
 */
public interface SsConfigNotifyRuleService{

    /**
     * 查询列表
     *
     * @return 实例对象
     */
    List<SsConfigNotifyRule> listEnable();

    /**
     * 关联通知路径列表
     *
     * @return 实例对象
     */
    List<ConfigNotifyRuleAndRouteDTO> listRelRoute();

    /**
     * 通过ID查询
     *
     * @return 实例对象
     */
    List<ConfigNotifyRuleAndRouteDTO> listRelRoute(List<Integer> ruleIds);

    /**
     * 通过ID、targetType查询
     *
     * @return 实例对象
     */
    List<ConfigNotifyRuleAndRouteDTO> listRelRoute(List<Integer> ruleIds, String targetType);

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsConfigNotifyRule getById(Integer id);

    /**
     * 新增数据
     *
     * @param configNotifyRuleVO 实例对象
     * @return 实例对象
     */
    int save(ConfigNotifyRuleVO configNotifyRuleVO);

    /**
     * 修改数据
     *
     * @param configNotifyRuleVO 实例对象
     * @return 实例对象
     */
    int update(ConfigNotifyRuleVO configNotifyRuleVO);
    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    int deleteById(Integer id);
}