package com.bixww.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sys.model.SysRolesDepts;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysRolesDeptsMapper extends BaseMapper<SysRolesDepts> {
    default List<SysRolesDepts> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesDepts>().eqIfPresent("role_id",roleId));
    }
}