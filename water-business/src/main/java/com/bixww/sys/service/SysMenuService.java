package com.bixww.sys.service;

import com.bixww.sys.dto.SysMenuDto;
import com.bixww.sys.query.SysMenuQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 系统菜单Service
 * @author water-platform
 * @date 2020-04-18 10:11:50
 */
public interface SysMenuService{
     /**
      * 创建
      */
     int insert(SysMenuDto sysMenuDTO);

     /**
      * 查询
      */
     List<SysMenuDto> list(SysMenuQuery query);


     int delete(SysMenuQuery sysMenuQuery);

     /**
      * 修改
      */
     int update(SysMenuDto sysMenuDTO);

     /**
      *删除多项
      */
     int deleteMultiple(ArrayList<String> MenuList);
}
