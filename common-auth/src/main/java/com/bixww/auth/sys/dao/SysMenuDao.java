package com.bixww.auth.sys.dao;

import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.model.SysMenu;
import org.apache.ibatis.annotations.Param;


import java.util.List;

/**
 * @description 系统菜单Dao
 * @author water-platform
 * @date 2020-04-18 10:11:50
 */
public interface SysMenuDao{

    /**
     * 获取用户所有可访问资源
     */
    List<SysMenuDto> list(@Param("adminId") String adminId);

    /**
     * 获取用户所有可访问资源（带sysId过滤）
     */
    List<SysMenuDto> listBySysId(@Param("adminId") String adminId, @Param("sysId") String sysId);

    /**
     * 获取用户通过角色-系统关联可访问的资源（角色→系统→菜单）
     */
    List<SysMenuDto> listByRoleSystems(@Param("adminId") String adminId);

    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysMenu> sysMenuList);
}
