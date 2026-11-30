package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysUsersRolesMapper extends BaseMapper<SysUsersRoles> {
    default List<SysUsersRoles> list(String userId) {
        return selectList(new QueryWrapperX<SysUsersRoles>().eqIfPresent("user_id",userId));
    }
    default int deleteByUserId(String userId) {
        return delete(new QueryWrapper<SysUsersRoles>().eq("user_id",userId));
    }
}