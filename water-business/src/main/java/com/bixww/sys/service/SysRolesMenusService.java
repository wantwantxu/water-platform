package com.bixww.sys.service;

import com.bixww.sys.model.SysRolesMenus;

import java.util.List;

/**
 * @author water-platform
 * @description 角色菜单关联Service
 * @date 2020-05-06 11:01:03
 */
public interface SysRolesMenusService {
    /**
     * 获取所有
     */
    List<SysRolesMenus> list(String roleId);
    /**
     * 获取所有
     */
    List<SysRolesMenus> listByRoleId(String roleId);

    /**
     * 创建
     */
    int insert(SysRolesMenus sysRolesMenus);

    /**
     * 批量删除
     */
    int delete(String roleId);

    int insertList( List<SysRolesMenus> sysRolesMenus);
}
