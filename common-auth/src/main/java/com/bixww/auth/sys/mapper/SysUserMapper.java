package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.query.SysUserQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {
    default SysUser get(String username) {
        return login(username, null);
    }

    default SysUser login(String username, String password) {
        return selectOne(new QueryWrapperX<SysUser>().eq("username", username).eqIfPresent("password", password));
    }

    default List<SysUser> list(SysUserQuery userDto) {
        return selectList(new QueryWrapperX<SysUser>().like(StringUtils.isNotBlank(userDto.getName()),"name", '%'+userDto.getName()+'%')
                .like(StringUtils.isNotBlank(userDto.getName()),"enabled", '%'+userDto.getName()+'%'));
    }
    //等值查询
    default SysUser selectUserByUsername(SysUserDto sysUserDto) {
        return selectOne(new QueryWrapperX<SysUser>().eq("username", sysUserDto.getUsername()));
    }

    //删除多项
    default int delete(ArrayList<String> userList){
        if (userList != null && userList.size() > 0) {
            return deleteBatchIds(userList);
        } else {
            return 1;
        }
    }
}
