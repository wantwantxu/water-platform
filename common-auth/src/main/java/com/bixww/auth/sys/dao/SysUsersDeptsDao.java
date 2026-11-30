package com.bixww.auth.sys.dao;


import com.bixww.auth.sys.dto.DeptUserFlatDto;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.model.SysUsersDepts;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description sys_users_deptsDao
 * @author water-platform
 * @date 2020-05-10 23:37:11
 */
public interface SysUsersDeptsDao{
    List<DeptUserFlatDto> listDeptUserFlat();
    /**
     * 根据部门ID查询用户列表
     */
    List<SysUser> listUsersWithDept(@Param("deptId") String deptId);
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysUsersDepts> sysUsersDeptsList);
}
