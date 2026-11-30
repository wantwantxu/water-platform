package com.bixww.auth.sys.dao;


import com.bixww.auth.sys.model.SysRolesDepts;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description 角色部门关联Dao
 * @author water-platform
 * @date 2020-05-06 10:50:14
 */
public interface SysRolesDeptsDao{
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysRolesDepts> sysRolesDeptsList);
}
