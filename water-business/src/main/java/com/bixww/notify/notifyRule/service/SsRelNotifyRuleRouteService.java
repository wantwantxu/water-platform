package com.bixww.notify.notifyRule.service;

import com.bixww.notify.notifyRule.model.SsRelNotifyRuleRoute;

/**
 * 通知路径表;(ss_rel_notifyRule_route)表服务接口
 * @author : http://www.chiner.pro
 * @date : 2025-6-6
 */
public interface SsRelNotifyRuleRouteService {
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsRelNotifyRuleRoute getById(Integer id);
    /**
     * 新增数据
     *
     * @param ssRelNotifyruleRoute 实例对象
     * @return 实例对象
     */
    int save(SsRelNotifyRuleRoute ssRelNotifyruleRoute);
    /** 
     * 更新数据
     *
     * @param ssRelNotifyruleRoute 实例对象
     * @return 实例对象
     */
    int update(SsRelNotifyRuleRoute ssRelNotifyruleRoute);
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    int deleteById(Integer id);
    /**
     * 通过通知规则ID删除数据
     *
     * @param notifyRuleId 主键
     * @return 是否成功
     */
    int deleteByNotifyRuleId(Integer notifyRuleId);
}