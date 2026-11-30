package com.bixww.auth.sys.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.query.SysUserQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @description 系统用户Dao
 * @author water-platform
 * @date 2020-04-17 15:20:02
 */
public interface SysUserDao extends BaseMapper<SysUser> {
    /**
     * 查询
     * @return
     */
    List<SysUserDto> getList(@Param("queryParam") SysUserQuery queryParam);

    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysUser> sysUserList);


    /**
     * 用户登录前校验是否为初始密码
     */
    SysUserDto userLoginCheck(@Param("queryParam") SysUserQuery queryParam);


    /**
     * 修改用户的密码和password_modified_date字段时间
     */
    int updateSysUser(@Param("queryParam") SysUser sysUser);
}
