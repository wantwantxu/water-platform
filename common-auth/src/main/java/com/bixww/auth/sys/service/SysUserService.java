package com.bixww.auth.sys.service;

import com.bixww.auth.sys.bo.AdminUserDetails;
import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.query.SysUserQuery;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;

/**
 * @author water-platform
 * @description 系统用户Service
 * @date 2020-04-17 15:01:50
 */
public interface SysUserService {

    SysUserDto getCurrentUser();

    AdminUserDetails getAdminUserDetail(String username);

    /**
     * 分页查询
     */
    List<SysMenuDto> listResource(String userId);

    /**
     * 按系统ID过滤查询用户有权限的资源
     */
    List<SysMenuDto> listResource(String userId, String sysId);

    UserDetails authenticate(String username, String password);

    /**
     * 创建
     */
    int insertSysUser(SysUserDto sysUserDto);

    /**
     * 根据用户名得到用户信处
     */
    SysUserDto getByUsername(String username);

    /**
     * 根据手机号查询用户信息（含角色 dataScope、部门列表、角色列表）。
     * 供短信/App 登录使用。
     *
     * @param phone 手机号
     * @return 用户信息 DTO，不存在时返回 null
     */
    SysUserDto getByMobile(String phone);

    UserDetails getUserDetailsByUsername(String username);

    /**
     * 分页查询
     */
    List<SysUserDto> list(SysUserQuery query);


    int delete(SysUserQuery query);


    /**
     * 修改
     */
    int update(SysUserDto sysUserDto);

    /**
     * 通用置空字段
     */
    int clearField(String userId, String fieldName);

    /**
     * 根据用户名锁定账号（将 lockout 置为 1）。
     * 供认证服务在登录失败次数达阈值时调用。
     *
     * @param username 用户名
     * @return 受影响行数
     */
    int updateLockout(String username);

    /*
    联表查询
     */
//    List<SysUser> getList(SysUserQuery query);

    SysUser selectUserByUsername(SysUserDto sysUserDto);

    SysUser getById(String id);

    /**
     * 删除多项
     */
    int delete(ArrayList<String> userList);

    /**
     * 功能描述: 用户登录前校验是否为初始密码
     **/
    Boolean userLoginCheck(SysUserQuery query);


    /**
     * 功能描述: 登录时的修改密码
     **/
    String loginUpdatePassword(SysUserQuery query);
}
