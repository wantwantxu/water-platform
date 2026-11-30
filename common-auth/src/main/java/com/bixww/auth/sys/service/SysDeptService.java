package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysDeptDto;
import com.bixww.auth.sys.query.SysDeptQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 部门Service
 * @author water-platform
 * @date 2020-04-20 11:49:08
 */
public interface SysDeptService{
     /**
      * 创建
      */
     int insertSysDept(SysDeptDto sysDeptDTO);

     /**
      * 根据上级Id得到下级所有
      */
     List<SysDeptDto> listChildrensByPid(String pid);

     /**
      * 条件查询
      */
     List<SysDeptDto> list(SysDeptQuery query);


     /**
      * 删除
      */
     int delete(SysDeptQuery query);

     /**
      * 修改
      */
     int update(SysDeptDto sysDeptDTO);

     /**
      *删除多项
      */
     int deleteMultiple(ArrayList<String> deptList);
}
