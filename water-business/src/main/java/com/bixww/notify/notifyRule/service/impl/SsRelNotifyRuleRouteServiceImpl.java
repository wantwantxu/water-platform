package com.bixww.notify.notifyRule.service.impl;

import com.bixww.notify.notifyRule.mapper.SsRelNotifyRuleRouteMapper;
import com.bixww.notify.notifyRule.model.SsRelNotifyRuleRoute;
import com.bixww.notify.notifyRule.service.SsRelNotifyRuleRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
 /**
 * 通知路径表;(ss_rel_notifyRule_route)表服务实现类
 * @date : 2025-6-6
 */
@Service
public class SsRelNotifyRuleRouteServiceImpl implements SsRelNotifyRuleRouteService {
    @Autowired
    private SsRelNotifyRuleRouteMapper ssRelNotifyruleRouteMapper;
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    public SsRelNotifyRuleRoute getById(Integer id){
        return ssRelNotifyruleRouteMapper.selectById(id);
    }
    

    /** 
     * 新增数据
     *
     * @param ssRelNotifyruleRoute 实例对象
     * @return 实例对象
     */
    public int save(SsRelNotifyRuleRoute ssRelNotifyruleRoute){
        return ssRelNotifyruleRouteMapper.insert(ssRelNotifyruleRoute);
    }

     @Override
     public int update(SsRelNotifyRuleRoute ssRelNotifyruleRoute) {
         return ssRelNotifyruleRouteMapper.updateById(ssRelNotifyruleRoute);
     }


     /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    public int deleteById(Integer id){
        return ssRelNotifyruleRouteMapper.deleteById(id);
    }

     @Override
     public int deleteByNotifyRuleId(Integer notifyRuleId) {
         return ssRelNotifyruleRouteMapper.deleteByNotifyRuleId(notifyRuleId);
     }
 }