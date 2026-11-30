package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SysRolesBaseLayers;

import java.util.List;

/**
 * 角色-底图关联Service
 */
public interface SysRolesBaseLayersService {

    /**
     * 根据角色ID查询关联的底图列表
     */
    List<SysRolesBaseLayers> list(String roleId);

    /**
     * 创建单条关联
     */
    int insert(SysRolesBaseLayers sysRolesBaseLayers);

    /**
     * 删除关联
     */
    int delete(String id);

    /**
     * 批量保存角色-底图关联（覆盖式：先删后插）
     *
     * @param roleId       角色ID
     * @param baseLayerIds 底图ID列表
     */
    int saveBatch(String roleId, List<Long> baseLayerIds);

    /**
     * 根据角色ID删除所有底图关联
     */
    int deleteByRoleId(String roleId);
}
