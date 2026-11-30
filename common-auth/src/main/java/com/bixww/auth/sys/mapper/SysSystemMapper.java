package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysSystem;
import com.bixww.auth.sys.query.SysSystemQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SysSystemMapper extends BaseMapper<SysSystem> {

    default List<SysSystem> list(SysSystemQuery query) {
        return selectList(new QueryWrapperX<SysSystem>()
                .eqIfPresent("id", query.getId())
                .like(StringUtils.isNotBlank(query.getName()), "name", '%' + query.getName() + '%')
                .eqIfPresent("code", query.getCode())
                .eqIfPresent("status", query.getStatus())
                .orderByAsc("sort"));
    }

    default int deleteMultiple(ArrayList<String> systemList) {
        if (systemList != null && systemList.size() > 0) {
            return deleteBatchIds(systemList);
        } else {
            return 1;
        }
    }
}
