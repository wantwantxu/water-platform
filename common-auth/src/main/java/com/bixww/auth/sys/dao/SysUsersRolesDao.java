package com.bixww.auth.sys.dao;


import com.bixww.auth.sys.model.SysMenu;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.model.SysUsersRoles;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description 用户角色关联Dao
 * @author water-platform
 * @date 2020-05-06 11:02:42
 */
public interface SysUsersRolesDao{
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysUsersRoles> sysUsersRolesList);

    List<SysRole> listRoles(@Param("userId") String userId);

    List<SysMenu> listRoleMenus(@Param("userId") String userId);
}
