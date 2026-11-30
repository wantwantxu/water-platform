package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysLog;
import com.bixww.auth.sys.query.SysLogQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysLogMapper extends BaseMapper<SysLog> {
    default List<SysLog> list(SysLogQuery query) {
        return selectList(new QueryWrapperX<SysLog>().eqIfPresent("id", query.getId()));
    }
}