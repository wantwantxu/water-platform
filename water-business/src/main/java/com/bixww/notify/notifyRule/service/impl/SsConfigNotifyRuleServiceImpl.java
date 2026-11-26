package com.bixww.notify.notifyRule.service.impl;

import com.bixww.notify.notifyRule.dao.SsConfigNotifyRuleDao;
import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleAndRouteDTO;
import com.bixww.notify.notifyRule.mapper.SsConfigNotifyRuleMapper;
import com.bixww.notify.notifyRule.model.SsConfigNotifyRule;
import com.bixww.notify.notifyRule.model.SsRelNotifyRuleRoute;
import com.bixww.notify.notifyRule.service.SsConfigNotifyRuleService;
import com.bixww.notify.notifyRule.service.SsRelNotifyRuleRouteService;
import com.bixww.notify.notifyRule.vo.ConfigNotifyRuleRouteVO;
import com.bixww.notify.notifyRule.vo.ConfigNotifyRuleVO;
import com.bixww.xcommon.constants.StatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 通知规则主表;(ss_config_notify_rule)表服务实现类
 * @date : 2025-6-6
 */
@Service
public class SsConfigNotifyRuleServiceImpl implements SsConfigNotifyRuleService {
    @Autowired
    private SsConfigNotifyRuleMapper ssConfigNotifyRuleMapper;
    @Autowired
    private SsConfigNotifyRuleDao ssConfigNotifyRuleDao;
    @Autowired
    private SsRelNotifyRuleRouteService ssRelNotifyRuleRouteService;

    @Override
    public List<SsConfigNotifyRule> listEnable() {
        return ssConfigNotifyRuleMapper.list(String.valueOf(StatusEnum.ENABLED.getNumCode()));
    }

    @Override
    public List<ConfigNotifyRuleAndRouteDTO> listRelRoute() {
        return ssConfigNotifyRuleDao.listRelRoute(null, null);
    }

    @Override
    public List<ConfigNotifyRuleAndRouteDTO> listRelRoute(List<Integer> ruleIds) {
        return ssConfigNotifyRuleDao.listRelRoute(ruleIds, null);
    }

    @Override
    public List<ConfigNotifyRuleAndRouteDTO> listRelRoute(List<Integer> ruleIds, String targetType) {
        return ssConfigNotifyRuleDao.listRelRoute(ruleIds, targetType);
    }

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    public SsConfigNotifyRule getById(Integer id){
        return ssConfigNotifyRuleMapper.selectById(id);
    }


    /**
     * 新增数据
     *
     * @param configNotifyRuleVO 实例对象
     * @return 实例对象
     */
    @Transactional
    public int save(ConfigNotifyRuleVO configNotifyRuleVO){
        SsConfigNotifyRule ssConfigNotifyRule = new SsConfigNotifyRule();
        ssConfigNotifyRule.setRuleCode(configNotifyRuleVO.getRuleCode());
        ssConfigNotifyRule.setDescription(configNotifyRuleVO.getDescription());
        ssConfigNotifyRule.setRuleName(configNotifyRuleVO.getRuleName());
        ssConfigNotifyRule.setStatus(configNotifyRuleVO.getStatus());
        ssConfigNotifyRule.setRepeatWindowMinutes(configNotifyRuleVO.getRepeatWindowMinutes());
        ssConfigNotifyRule.setMaxNotifyCount(configNotifyRuleVO.getMaxNotifyCount());
        //ssConfigNotifyRule.setStartTime(configNotifyRuleVO.getStartTime());
        //ssConfigNotifyRule.setEndTime(configNotifyRuleVO.getEndTime());
        int result = ssConfigNotifyRuleMapper.insert(ssConfigNotifyRule);

        List<ConfigNotifyRuleRouteVO> configNotifyRuleRouteVOList = configNotifyRuleVO.getRelNotifyRuleRoutes();

        for(ConfigNotifyRuleRouteVO configNotifyRuleRouteVO: configNotifyRuleRouteVOList){
            SsRelNotifyRuleRoute ssRelConfigWarnNotifyRule = new SsRelNotifyRuleRoute();
            ssRelConfigWarnNotifyRule.setNotifyRuleId(ssConfigNotifyRule.getId());
            ssRelConfigWarnNotifyRule.setNotifyMethod(configNotifyRuleRouteVO.getNotifyMethod());
            ssRelConfigWarnNotifyRule.setPersonnelTagId(configNotifyRuleRouteVO.getPersonnelTagId());
            ssRelConfigWarnNotifyRule.setTargetType(configNotifyRuleRouteVO.getTargetType());
            ssRelConfigWarnNotifyRule.setLevel(configNotifyRuleRouteVO.getLevel());
            ssRelConfigWarnNotifyRule.setEscalationMinutes(configNotifyRuleRouteVO.getEscalationMinutes());
            result += ssRelNotifyRuleRouteService.save(ssRelConfigWarnNotifyRule);
        }
        return result;
    }

     @Override
     @Transactional
     public int update(ConfigNotifyRuleVO configNotifyRuleVO) {
         Integer notifyRuleId = configNotifyRuleVO.getId();
         List<ConfigNotifyRuleRouteVO> configNotifyRuleRouteVOList = configNotifyRuleVO.getRelNotifyRuleRoutes();

         SsConfigNotifyRule ssConfigNotifyRule = ssConfigNotifyRuleMapper.selectById(notifyRuleId);
         ssConfigNotifyRule.setRuleCode(configNotifyRuleVO.getRuleCode());
         ssConfigNotifyRule.setRuleName(configNotifyRuleVO.getRuleName());
         ssConfigNotifyRule.setDescription(configNotifyRuleVO.getDescription());
         //ssConfigNotifyRule.setStartTime(configNotifyRuleVO.getStartTime());
         //ssConfigNotifyRule.setEndTime(configNotifyRuleVO.getEndTime());
         ssConfigNotifyRule.setStatus(configNotifyRuleVO.getStatus());
         ssConfigNotifyRule.setRepeatWindowMinutes(configNotifyRuleVO.getRepeatWindowMinutes());
         ssConfigNotifyRule.setMaxNotifyCount(configNotifyRuleVO.getMaxNotifyCount());
         int result = ssConfigNotifyRuleMapper.updateById(ssConfigNotifyRule);

         result += ssRelNotifyRuleRouteService.deleteByNotifyRuleId(notifyRuleId);
         for(ConfigNotifyRuleRouteVO configNotifyRuleRouteVO: configNotifyRuleRouteVOList) {
             SsRelNotifyRuleRoute ssRelConfigWarnNotifyRule = new SsRelNotifyRuleRoute();
             ssRelConfigWarnNotifyRule.setNotifyRuleId(ssConfigNotifyRule.getId());
             ssRelConfigWarnNotifyRule.setNotifyMethod(configNotifyRuleRouteVO.getNotifyMethod());
             ssRelConfigWarnNotifyRule.setPersonnelTagId(configNotifyRuleRouteVO.getPersonnelTagId());
             ssRelConfigWarnNotifyRule.setLevel(configNotifyRuleRouteVO.getLevel());
             ssRelConfigWarnNotifyRule.setTargetType(configNotifyRuleRouteVO.getTargetType());
             ssRelConfigWarnNotifyRule.setEscalationMinutes(configNotifyRuleRouteVO.getEscalationMinutes());
             result += ssRelNotifyRuleRouteService.save(ssRelConfigWarnNotifyRule);
         }
         result += ssConfigNotifyRuleMapper.updateById(ssConfigNotifyRule);
         return result;
     }


     /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Transactional
    public int deleteById(Integer id){
        int result = ssConfigNotifyRuleMapper.deleteById(id);
        result += ssRelNotifyRuleRouteService.deleteByNotifyRuleId(id);
        return result;
    }
}