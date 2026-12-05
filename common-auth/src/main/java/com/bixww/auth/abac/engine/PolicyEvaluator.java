package com.bixww.auth.abac.engine;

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
     * 当前角色集合对应的授权版本。用于请求级/本地缓存，角色、策略或站点属性变化后必须变化。
     *
     * @param roleIds 用户拥有的角色ID列表
     * @return 版本标识；返回 null 表示实现方不提供版本，调用方退化为不缓存
     */
    default String scopeVersion(List<String> roleIds) {
        return null;
    }

    /**
     * 使所有最终作用域缓存失效（策略/站点变更时调用）。
     */
    default void invalidateScopeCaches() {
        // 默认无操作，兼容自定义实现
    }

    /**
     * 策略发生变化时递增策略版本（由发布方调用一次，避免多实例版本不一致）。
     */
    default void bumpPolicyVersion() {
        invalidateScopeCaches();
    }

    /**
     * 站点属性发生变化时递增站点版本（由发布方调用一次）。
     */
    default void bumpStationVersion() {
        invalidateScopeCaches();
    }

    /**
     * 确保角色组合的授权关系已物化到 ss_sys_abac_scope，返回作用域键。
     * SQL 侧统一用标准 EXISTS semi-join 过滤，不依赖数组/RLS 等数据库专有语法。
     *
     * @param roleIds     角色集合
     * @param version     当前授权版本
     * @param allowedStcds 该角色组合的最终允许站点集合；null 表示全部站点
     * @return 作用域键；null 表示实现方不支持物化，调用方退化为普通作用域
     */
    default String ensureScope(List<String> roleIds, String version, Set<String> allowedStcds) {
        return null;
    }

    /**
     * 授权变更后的增量重算：按已登记的角色组合重新物化，不做全表全量重建。
     * @param changedRoleId 发生变化的角色；null 表示站点属性变更，需重算所有登记组合
     * @return 重算的组合数
     */
    default int rebuildAffectedScopes(String changedRoleId) {
        return 0;
    }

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
