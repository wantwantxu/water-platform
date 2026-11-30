package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SysRolesSystems;

import java.util.List;

/**
 * 角色-系统关联Service
 */
public interface SysRolesSystemsService {

    /**
     * 根据角色ID查询关联的系统列表
     */
    List<SysRolesSystems> list(String roleId);

    /**
     * 创建单条关联
     */
    int insert(SysRolesSystems sysRolesSystems);

    /**
     * 删除关联
     */
    int delete(String id);

    /**
     * 批量保存角色-系统关联（覆盖式：先删后插）
     *
     * @param roleId    角色ID
     * @param systemIds 系统ID列表
     */
    int saveBatch(String roleId, List<String> systemIds);

    /**
     * 根据角色ID删除所有系统关联
     */
    int deleteByRoleId(String roleId);
}
