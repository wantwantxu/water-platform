package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SysUsersRoles;

import java.util.List;

/**
 * 用户角色关联Service
 */
public interface SysUsersRolesService {

    List<SysUsersRoles> listByUserId(String userId);

    /**
     * 创建单条关联
     */
    int insert(SysUsersRoles sysUsersRoles);

    /**
     * 删除关联
     */
    int delete(String userId);

    int deleteByUserId(String userId);

    int deleteById(String id);

    int update(SysUsersRoles sysUsersRoles);

    /**
     * 批量保存用户-角色关联（覆盖式：先删后插）
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     * @return 新增关联数
     */
    int saveBatch(String userId, List<String> roleIds);
}
