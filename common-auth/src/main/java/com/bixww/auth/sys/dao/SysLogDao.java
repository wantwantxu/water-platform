package com.bixww.auth.sys.dao;


import com.bixww.auth.sys.model.SysLog;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description sys_logDao
 * @author water-platform
 * @date 2020-10-28 23:57:31
 */
public interface SysLogDao{
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysLog> sysLogList);
}
