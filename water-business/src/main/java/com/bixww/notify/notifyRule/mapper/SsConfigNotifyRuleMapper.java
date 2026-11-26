package com.bixww.notify.notifyRule.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.bixww.notify.notifyRule.model.SsConfigNotifyRule;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通知规则主表;(ss_config_notify_rule)表数据库访问层
 * @author : http://www.chiner.pro
 * @date : 2025-6-6
 */
@Mapper
public interface SsConfigNotifyRuleMapper  extends BaseMapper<SsConfigNotifyRule> {
    default List<SsConfigNotifyRule> list(String status) {
        return selectList(new QueryWrapperX<SsConfigNotifyRule>().eq("status", status));
    }
    /** 
     * 分页查询指定行数据
     *
     * @param page 分页参数
     * @param wrapper 动态查询条件
     * @return 分页对象列表
     */
    IPage<SsConfigNotifyRule> selectByPage(IPage<SsConfigNotifyRule> page , @Param(Constants.WRAPPER) Wrapper<SsConfigNotifyRule> wrapper);
}