package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysDataPolicyDto;
import com.bixww.auth.sys.dto.PolicyPreviewResult;
import com.bixww.auth.sys.model.SysDataPolicy;
import com.bixww.auth.sys.query.SysDataPolicyQuery;

import java.util.List;

/**
 * ABAC数据访问策略Service
 */
public interface SysDataPolicyService {

    /**
     * 条件查询策略列表
     */
    List<SysDataPolicyDto> list(SysDataPolicyQuery query);

    /**
     * 根据ID查询
     */
    SysDataPolicy getById(String id);

    /**
     * 根据角色ID查询策略列表
     */
    List<SysDataPolicy> listByRoleId(String roleId);

    /**
     * 根据角色ID列表批量查询策略
     */
    List<SysDataPolicy> listByRoleIds(List<String> roleIds);

    /**
     * 新增策略
     */
    int insert(SysDataPolicyDto dto);

    /**
     * 更新策略
     */
    int update(SysDataPolicyDto dto);

    /**
     * 删除策略
     */
    int delete(String id);

    /**
     * 根据角色ID删除策略
     */
    int deleteByRoleId(String roleId);

    /**
     * 预览策略表达式匹配的站点
     *
     * @param expression 策略表达式
     * @param limit      最大返回站点数
     * @return 预览结果（匹配数量 + 站点列表）
     */
    PolicyPreviewResult previewExpression(String expression, int limit);

    /**
     * 预览角色关联的所有策略求值结果
     *
     * @param roleId 角色ID
     * @param limit  最大返回站点数
     * @return 预览结果
     */
    PolicyPreviewResult previewByRoleId(String roleId, int limit);
}
