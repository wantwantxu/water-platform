package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysUsersDepts;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysUsersDeptsMapper extends BaseMapper<SysUsersDepts> {
    default List<SysUsersDepts> listByUserId(String userId) {
        return selectList(new QueryWrapperX<SysUsersDepts>().eqIfPresent("user_id", userId));
    }
    default int deleteByUserId(String userId) {
        return delete(new QueryWrapper<SysUsersDepts>().eq("user_id", userId));
    }
}