package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SysRolesDepts;

import java.util.List;

/**
 * 角色部门关联Service
 */
public interface SysRolesDeptsService {

    /**
     * 根据角色ID查询关联的部门列表
     */
    List<SysRolesDepts> list(String roleId);

    /**
     * 创建单条关联
     */
    int insert(SysRolesDepts sysRolesDepts);

    /**
     * 删除关联
     */
    int delete(String id);

    /**
     * 批量保存角色-部门关联（覆盖式：先删后插）
     *
     * @param roleId  角色ID
     * @param deptIds 部门ID列表
     */
    int saveBatch(String roleId, List<String> deptIds);

    /**
     * 根据角色ID删除所有部门关联
     */
    int deleteByRoleId(String roleId);
}
