package com.bixww.sys.dao;


import com.bixww.sys.model.SysRolesMenus;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @description 角色菜单关联Dao
 * @author water-platform
 * @date 2020-05-06 11:01:03
 */
public interface SysRolesMenusDao{
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysRolesMenus> sysRolesMenusList);
}
