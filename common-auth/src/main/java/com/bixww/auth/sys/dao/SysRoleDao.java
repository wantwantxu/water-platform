package com.bixww.auth.sys.dao;


import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.query.SysRoleQuery;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description 角色表Dao
 * @author water-platform
 * @date 2020-04-21 15:41:29
 */
public interface SysRoleDao{
    /**
     * 查询
     */
    List<SysRole> getList(@Param("queryParam") SysRoleQuery queryParam);

    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysRole> sysRoleList);
}
