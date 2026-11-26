package com.bixww.secure.abac.engine;

import java.util.List;
import java.util.Set;

/**
 * 策略求值接口
 *
 * 根据角色ID列表求值出允许访问的站点编码集合。
 * ABAC 引擎核心入口。
 */
public interface PolicyEvaluator {

    /**
     * 根据角色ID列表求值出允许访问的站点编码集合
     *
     * @param roleIds 用户拥有的角色ID列表
     * @return 允许访问的站点编码集合；空集合表示无任何站点权限；null 表示超级管理员
     */
    Set<String> evaluate(List<String> roleIds);

    /**
     * 刷新指定角色的策略缓存
     *
     * @param roleId 角色ID
     */
    void refreshCache(String roleId);

    /**
     * 刷新所有策略缓存
     */
    void refreshAllCache();

    /**
     * 预览策略表达式匹配的站点编码集合（管理界面使用）
     *
     * @param expression 策略表达式
     * @return 匹配的站点编码集合
     */
    Set<String> previewExpression(String expression);
}
