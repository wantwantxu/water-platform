package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SysRolesLayers;

import java.util.List;

/**
 * 角色-图层关联Service
 */
public interface SysRolesLayersService {

    /**
     * 根据角色ID查询关联的图层列表
     */
    List<SysRolesLayers> list(String roleId);

    /**
     * 创建单条关联
     */
    int insert(SysRolesLayers sysRolesLayers);

    /**
     * 删除关联
     */
    int delete(String id);

    /**
     * 批量保存角色-图层关联（覆盖式：先删后插）
     *
     * @param roleId   角色ID
     * @param layerIds 图层ID列表
     */
    int saveBatch(String roleId, List<Long> layerIds);

    /**
     * 根据角色ID删除所有图层关联
     */
    int deleteByRoleId(String roleId);
}
