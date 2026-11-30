package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRolesClients;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysRolesClientsMapper extends BaseMapper<SysRolesClients> {
    default List<SysRolesClients> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesClients>().eqIfPresent("role_id", roleId));
    }
}
