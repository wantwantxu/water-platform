package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRolesMenus;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysRolesMenusMapper extends BaseMapper<SysRolesMenus> {
    default List<SysRolesMenus> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesMenus>().eqIfPresent("role_id",roleId));
    }
}
