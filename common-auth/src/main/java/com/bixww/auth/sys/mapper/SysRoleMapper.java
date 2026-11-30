package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.query.SysRoleQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SysRoleMapper extends BaseMapper<SysRole> {
    default List<SysRole> list(SysRoleQuery query) {
        return selectList(new QueryWrapperX<SysRole>().eqIfPresent("id",query.getId()).like(StringUtils.isNotBlank(query.getName()),"name", '%'+query.getName()+'%'));
    }

    //删除多项
    default int deleteMultiple(ArrayList<String> roleList){
        if (roleList != null && roleList.size() > 0) {
            return deleteBatchIds(roleList);
        } else {
            return 1;
        }
    }
}
