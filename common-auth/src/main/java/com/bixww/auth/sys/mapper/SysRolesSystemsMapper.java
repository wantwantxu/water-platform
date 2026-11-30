package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRolesSystems;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysRolesSystemsMapper extends BaseMapper<SysRolesSystems> {

    default List<SysRolesSystems> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesSystems>().eqIfPresent("role_id", roleId));
    }

    default List<SysRolesSystems> listBySystemId(String systemId) {
        return selectList(new QueryWrapperX<SysRolesSystems>().eqIfPresent("system_id", systemId));
    }
}
