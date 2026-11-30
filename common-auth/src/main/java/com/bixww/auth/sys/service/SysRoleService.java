package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysRoleDto;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.query.SysRoleQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 角色表Service
 * @author water-platform
 * @date 2020-04-21 15:41:29
 */
public interface SysRoleService{
     /**
      * 获取所有
      * @return
      */
     List<SysRole> list(SysRoleQuery query);

     /**
      * 创建
      */
     int insert(SysRoleDto sysRoleDTO);


     int delete(SysRoleQuery query);

     /**
      * 修改
      */
     int update(SysRoleDto sysRoleInfoParam);

     /**
      *删除多项
      */
     int deleteMultiple(ArrayList<String> roleList);


}
