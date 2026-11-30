package com.bixww.auth.sys.service;

import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.model.SysUsersDepts;

import java.util.List;

/**
 * @author water-platform
 * @description sys_users_deptsService
 * @date 2020-05-10 23:37:11
 */
public interface SysUsersDeptsService {

     /**
      * 查询用户关联部门数据列表
      */
     List<SysUsersDepts> listByUserId(String userId);
     List<SysUser> listUsersByDeptId(String deptId);

     /**
      * 创建
      */
     int insert(SysUsersDepts sysUsersDepts);
     int deleteByUserId(String userId);

     /**
      * 批量删除
      */
     int delete(SysUsersDepts sysUsersDepts);

     int deleteById(String id);

     int update(SysUsersDepts sysUsersDepts);
}
