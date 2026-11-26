package com.bixww.threshold.service;

import com.bixww.threshold.model.SsRelConfigWarnNotifyRule;

import java.util.List;

/**
 * 报警配置与通知规则关联表;(ss_rel_configWarn_notifyRule)表服务接口
 * @date : 2025-6-6
 */
public interface SsRelConfigWarnNotifyRuleService {

    List<SsRelConfigWarnNotifyRule> list();

    SsRelConfigWarnNotifyRule list(Integer configWarnId, Integer notifyRuleId);

    /**
     * 根据报警配置表ID得到关联的规则表ID
     * @param configWarnId
     * @return
     */
    List<Integer> listRuleIdByConfigWarnId(Integer configWarnId);
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsRelConfigWarnNotifyRule getById(Integer id);
    
    /**
     * 新增数据
     *
     * @param ssRelConfigwarnNotifyrule 实例对象
     * @return 实例对象
     */
    void save(SsRelConfigWarnNotifyRule ssRelConfigwarnNotifyrule);

    void save(List<SsRelConfigWarnNotifyRule> list);
    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    int deleteById(Integer id);
    int deleteByConfigWarnId(Integer id);
}