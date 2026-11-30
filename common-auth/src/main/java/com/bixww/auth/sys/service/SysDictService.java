package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysDictDto;
import com.bixww.auth.sys.model.SysDict;
import com.bixww.auth.sys.query.SysDictQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @description 系统字典表Service
 * @author water-platform
 * @date 2020-04-23 11:54:20
 */
public interface SysDictService{
     /**
      * 获取所有
      */
     List<SysDict> list(SysDictQuery query);

     /**
      * 创建
      */
     int insert(SysDictDto sysDictDTO);

     int update(SysDictDto sysDictDTO);

     int delete(SysDictQuery query);

     /**
      *删除多项
      */
     int deleteMultiple(ArrayList<String> dictList);

     /**
      * 得到所有字典
      * @param query
      */
     Map<String,List<SysDict>> getDictMap(SysDictQuery query);
}

