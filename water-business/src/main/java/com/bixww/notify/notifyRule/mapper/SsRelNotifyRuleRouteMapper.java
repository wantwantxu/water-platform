package com.bixww.notify.notifyRule.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.bixww.notify.notifyRule.model.SsRelNotifyRuleRoute;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 通知路径表;(ss_rel_notifyRule_route)表数据库访问层
 * @author : http://www.chiner.pro
 * @date : 2025-6-6
 */
@Mapper
public interface SsRelNotifyRuleRouteMapper extends BaseMapper<SsRelNotifyRuleRoute> {

    default int deleteByNotifyRuleId(Integer notifyRuleId) {
        return delete(new QueryWrapperX<SsRelNotifyRuleRoute>().eq("notify_rule_id", notifyRuleId));
    }


    /**
     * 分页查询指定行数据
     *
     * @param page 分页参数
     * @param wrapper 动态查询条件
     * @return 分页对象列表
     */
    IPage<SsRelNotifyRuleRoute> selectByPage(IPage<SsRelNotifyRuleRoute> page , @Param(Constants.WRAPPER) Wrapper<SsRelNotifyRuleRoute> wrapper);
}