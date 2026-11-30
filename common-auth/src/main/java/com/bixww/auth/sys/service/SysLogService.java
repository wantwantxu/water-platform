package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysLogDto;
import com.bixww.auth.sys.model.SysLog;
import com.bixww.auth.sys.query.SysLogQuery;

import java.util.List;

/**
 * @description sys_logService
 * @author water-platform
 * @date 2020-10-28 23:57:31
 */
public interface SysLogService{
     /**
      * 获取所有
      */
     List<SysLog> list(SysLogQuery queryParam);

     /**
      * 创建
      */
     int insert(SysLogDto sysLogDTO);

     /**
      * 批量删除
      */
     int delete(SysLogQuery sysLogQuery);

     /**
      * 修改
      */
     int update(SysLogDto sysLogDTO);
}
