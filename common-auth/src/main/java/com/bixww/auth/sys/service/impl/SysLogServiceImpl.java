package com.bixww.auth.sys.service.impl;


import com.bixww.auth.sys.convert.SysLogConvert;
import com.bixww.auth.sys.dao.SysLogDao;
import com.bixww.auth.sys.dto.SysLogDto;
import com.bixww.auth.sys.mapper.SysLogMapper;
import com.bixww.auth.sys.model.SysLog;
import com.bixww.auth.sys.query.SysLogQuery;
import com.bixww.auth.sys.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author water-platform
 * @description sys_logServiceImpl
 * @date 2020-10-28 23:57:31
 */
@Service
public class SysLogServiceImpl implements SysLogService {
    @Autowired
    private SysLogMapper sysLogMapper;
    @Autowired
    private SysLogDao sysLogDao;

    /**
     * 获取所有，不分页
     */
    public List<SysLog> list(SysLogQuery query) {
        return sysLogMapper.list(query);
    }

    /**
     * 创建
     */
    public int insert(SysLogDto sysLogDto) {
        return sysLogMapper.insert(SysLogConvert.INSTANCE.convert(sysLogDto));
    }

    /**
     * 删除
     */
    @Override
    public int delete(SysLogQuery query) {
        return sysLogMapper.deleteById(query.getId());
    }

    /**
     * 修改
     */
    public int update(SysLogDto sysLogDto) {
        return sysLogMapper.updateById(SysLogConvert.INSTANCE.convert(sysLogDto));
    }
}
