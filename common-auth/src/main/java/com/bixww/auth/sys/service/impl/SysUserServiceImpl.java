package com.bixww.auth.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.auth.sys.bo.AdminUserDetails;
import com.bixww.auth.sys.convert.SysUserConvert;
import com.bixww.auth.sys.dao.SysMenuDao;
import com.bixww.auth.sys.dao.SysUserDao;
import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.mapper.SysUserMapper;
import com.bixww.auth.sys.mapper.SysRoleMapper;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.model.SysUsersDepts;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.auth.sys.query.SysUserQuery;
import com.bixww.auth.sys.service.SysUserService;
import com.bixww.auth.sys.service.SysUsersDeptsService;
import com.bixww.auth.sys.service.SysUsersRolesService;
import com.bixww.xcommon.exception.Asserts;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author water-platform
 * @description 系统用户ServiceImpl
 * @date 2020-04-17 15:01:50
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();
  
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysMenuDao sysMenuDao;
    @Autowired
    private SysUserDao sysUserDao;
    @Autowired
    private SysUsersDeptsService sysUsersDeptsService;
    @Autowired
    private SysUsersRolesService sysUsersRolesService;
    @Autowired
    private SysRoleMapper sysRoleMapper;



    public SysUserDto getCurrentUser() {
        SecurityContext ctx = SecurityContextHolder.getContext();
        Authentication auth = ctx.getAuthentication();
        AdminUserDetails adminUserDetails = (AdminUserDetails) auth.getPrincipal();
        return adminUserDetails.getSysUserDTO();
    }

    public AdminUserDetails getAdminUserDetail(String username){
        SysUserDto sysUserDto = getByUsername(username);
        if(null != sysUserDto){
            List<SysMenuDto> menuList = sysMenuDao.list(sysUserDto.getId());
            return new AdminUserDetails(sysUserDto, menuList);
        }
        return null;
    }

    /**
     * 分页查询
     */
    public List<SysMenuDto> listResource(String userId) {
        List<SysMenuDto> permissionList = sysMenuDao.list(userId);
        return permissionList;
    }

    /**
     * 按系统ID过滤查询用户有权限的资源
     */
    @Override
    public List<SysMenuDto> listResource(String userId, String sysId) {
        if (StringUtils.isNotBlank(sysId)) {
            return sysMenuDao.listBySysId(userId, sysId);
        }
        return sysMenuDao.list(userId);
    }

    /**
     * 验证用户名和密码是否正确，仅用于认证流程，不生成 token
     * @param username 用户名
     * @param password 客户端已加密的密码
     * @return 如果验证通过，返回 UserDetails；否则抛出异常
     * @throws AuthenticationException 认证失败时抛出
     */
    @Override
    public UserDetails authenticate(String username, String password) {
        UserDetails userDetails = getUserDetailsByUsername(username);

        if (!ENCODER.matches(password, userDetails.getPassword())) {
            Asserts.fail("密码不正确");
        }

        if (!userDetails.isEnabled()) {
            Asserts.fail("帐号已被禁用");
        }

        return userDetails;  // 建议返回 UserDetails，供上层生成 token
    }

    /**
     * 分页查询
     */
    @Override
    public List<SysUserDto> list(SysUserQuery query) {
        return sysUserDao.getList(query);
    }


    /**
     * 创建
     */
    @Override
    @Transactional
    public int insertSysUser(SysUserDto sysUserDto) {
        SysUser sysUser = SysUserConvert.INSTANCE.convert(sysUserDto);
        sysUser.setPassword(ENCODER.encode(sysUserDto.getPassword()));
        sysUser.setCreateTime(new Date());
        int result = sysUserMapper.insert(sysUser);
        //增加user_dept中间表
        SysUsersDepts sysUsersDepts = new SysUsersDepts();
        sysUsersDepts.setDeptId(sysUserDto.getDeptId());
        sysUsersDepts.setUserId(sysUser.getId());
        result += sysUsersDeptsService.insert(sysUsersDepts);
        //增加user_role中间表
        SysUsersRoles sysUsersRoles = new SysUsersRoles();
        sysUsersRoles.setRoleId(sysUserDto.getRoleId());
        sysUsersRoles.setUserId(sysUser.getId());
        result += sysUsersRolesService.insert(sysUsersRoles);
        return result;
    }

    @Override
    public SysUserDto getByUsername(String username) {
        SysUserDto sysUserDto = SysUserConvert.INSTANCE.convert(sysUserMapper.get(username));
        fillAssociations(sysUserDto);
        return sysUserDto;
    }

    /**
     * 根据手机号查询用户信息（含角色 dataScope、部门列表、角色列表）。
     *
     * 等价于原先 feign 的 infoByMobile，供短信/App 登录使用。
     *
     * @param phone 手机号
     * @return 用户信息 DTO，不存在时返回 null
     */
    @Override
    public SysUserDto getByMobile(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }
        SysUser sysUser = sysUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysUser>().eq("phone", phone));
        SysUserDto sysUserDto = sysUser == null ? null : SysUserConvert.INSTANCE.convert(sysUser);
        fillAssociations(sysUserDto);
        return sysUserDto;
    }

    /**
     * 回填用户的关联信息：角色 dataScope、部门ID集合、角色ID集合。
     *
     * @param sysUserDto 用户 DTO（为 null 时直接返回）
     */
    private void fillAssociations(SysUserDto sysUserDto) {
        if (sysUserDto == null || sysUserDto.getId() == null) {
            return;
        }
        String userId = sysUserDto.getId();

        // 回填角色ID集合 + 第一个角色的 dataScope
        List<SysUsersRoles> userRoles = sysUsersRolesService.listByUserId(userId);
        if (com.bixww.xcommon.util.CollectionUtils.isNotEmpty(userRoles)) {
            List<String> roleIds = new ArrayList<>();
            for (SysUsersRoles userRole : userRoles) {
                if (userRole.getRoleId() != null) {
                    roleIds.add(userRole.getRoleId());
                }
            }
            sysUserDto.setRoleIds(roleIds);
            // 取第一个角色的 dataScope（多角色时取优先级最高的）
            String firstRoleId = userRoles.get(0).getRoleId();
            SysRole role = sysRoleMapper.selectById(firstRoleId);
            if (role != null && role.getDataScope() != null) {
                sysUserDto.setDataScope(role.getDataScope());
            }
        }

        // 回填部门ID集合
        List<SysUsersDepts> userDepts = sysUsersDeptsService.listByUserId(userId);
        if (com.bixww.xcommon.util.CollectionUtils.isNotEmpty(userDepts)) {
            List<String> deptIds = new ArrayList<>();
            for (SysUsersDepts userDept : userDepts) {
                if (userDept.getDeptId() != null) {
                    deptIds.add(userDept.getDeptId());
                }
            }
            sysUserDto.setDeptIds(deptIds);
        }
    }

    @Override
    public UserDetails getUserDetailsByUsername(String username) {
        //获取用户信息
        SysUserDto admin = getByUsername(username);
        if (admin != null) {
            List<SysMenuDto> resourceList = listResource(admin.getId());
            return new AdminUserDetails(admin,resourceList);
        }
        throw new UsernameNotFoundException("用户名或密码错误");
    }

    @Override
    public int delete(SysUserQuery query) {
        String id = query.getId();
        int result = 0;
        result += sysUserMapper.deleteById(query.getId());
        //根据用户id删除中间表数据 users_depts
        List<SysUsersDepts> sysUsersDepts = sysUsersDeptsService.listByUserId(id);
        for (SysUsersDepts sysUsersDept : sysUsersDepts) {
            result += sysUsersDeptsService.deleteById(sysUsersDept.getId());
        }
        //根据用户id删除中间表数据 users_roles
        List<SysUsersRoles> sysUsersRoles = sysUsersRolesService.listByUserId(id);
        for (SysUsersRoles sysUsersRole : sysUsersRoles) {
            result += sysUsersRolesService.deleteById(sysUsersRole.getId());
        }
        return result;
    }

    /**
     *删除多项
     */
    @Override
    @Transactional
    public int delete(ArrayList<String> userList) {
        int result = 0;
        for (String userId : userList) {
            SysUserQuery query = new SysUserQuery();
            query.setId(userId);
            result += delete(query);
        }
        return result;
    }


    /**
     * 功能描述: 用户登录前校验是否为初始密码
     **/
    @Override
    public Boolean userLoginCheck(SysUserQuery query) {

        SysUserQuery sysUserQuery = new SysUserQuery();
        sysUserQuery.setUsername(query.getUsername());
        SysUserDto sysUserDto = sysUserDao.userLoginCheck(sysUserQuery);
        Boolean message = false;
        if (sysUserDto != null){
            // 判断PASSWORD_MODIFIED_DATE时间是否为空, 如果不为空,就不是初始密码
            if (sysUserDto.getPasswordModifiedDate() != null){
                message = true;
            }
        }
        return message;
    }


    @Override
    public String loginUpdatePassword(SysUserQuery query) {

        SysUserQuery sysUserQuery = new SysUserQuery();
        sysUserQuery.setUsername(query.getUsername());
        SysUserDto sysUserDto = sysUserDao.userLoginCheck(sysUserQuery);

        String message = null;
        if (sysUserDto == null){
            message = "用户不存在!";
        }else {

            // 判断旧密码和数据库储存的密码是否一致
            boolean state = ENCODER.matches(query.getOldPass(), sysUserDto.getPassword());
            if (!state){
                message = "输入的旧密码错误!";
            }else {

                boolean matches = ENCODER.matches(query.getPassword(), sysUserDto.getPassword());
                // 判断修改后的密码和原始密码是否一致
                if (matches){
                    message = "修改后的密码和原始密码一致!";
                }else {
                    SysUser sysUser = new SysUser();
                    sysUser.setUsername(query.getUsername());
                    sysUser.setPassword(ENCODER.encode(query.getPassword()));
                    sysUser.setPasswordModifiedDate(new Date());
                    sysUserDao.updateSysUser(sysUser);
                    message = "修改成功!";
                }
            }
        }

        return message;
    }


    /**
     * 修改
     */
    @Override
    @Transactional
    public int update(SysUserDto sysUserDto) {
        String id = sysUserDto.getId();
        SysUser sysUser = sysUserMapper.selectById(id);
        // 如果密码为空，则不修改密码
        String password = sysUserDto.getPassword();
        if (StringUtils.isBlank(password)){
            sysUserDto.setPassword(sysUser.getPassword());
        }
        // 先删除关联的角色，部门
        int result = sysUsersDeptsService.deleteByUserId(sysUser.getId());
        result += sysUsersRolesService.deleteByUserId(sysUser.getId());

        BeanUtils.copyProperties(sysUserDto, sysUser);


        if(StringUtils.isNotBlank(password)){
            sysUser.setPassword(ENCODER.encode(sysUserDto.getPassword()));
        }
        //设置修改时间
        sysUser.setPasswordModifiedDate(new Date());
        result += sysUserMapper.updateById(sysUser);
        //增加user_dept中间表
        SysUsersDepts sysUsersDepts = new SysUsersDepts();
        sysUsersDepts.setDeptId(sysUserDto.getDeptId());
        sysUsersDepts.setUserId(sysUser.getId());
        result += sysUsersDeptsService.insert(sysUsersDepts);
        //增加user_role中间表
        SysUsersRoles sysUsersRoles = new SysUsersRoles();
        sysUsersRoles.setRoleId(sysUserDto.getRoleId());
        sysUsersRoles.setUserId(sysUser.getId());
        result += sysUsersRolesService.insert(sysUsersRoles);
        return result;
    }

    @Override
    @Transactional
    public int clearField(String userId, String fieldName) {
        if (StringUtils.isBlank(userId)) {
            Asserts.fail("用户id不能为空");
        }
        if (!Arrays.asList("email", "phone", "name", "sex", "wechat_id", "comments", "addvcd").contains(fieldName)) {
            throw new IllegalArgumentException("不支持清空的用户字段");
        }
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", userId).set(fieldName, null);
        return sysUserMapper.update(null, updateWrapper);
    }

    @Override
    public int updateLockout(String username) {
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("username", username).set("lockout", 1);
        return sysUserMapper.update(null, updateWrapper);
    }


    //等值查询
    @Override
    public SysUser selectUserByUsername(SysUserDto sysUserDto) {
        return sysUserMapper.selectUserByUsername(sysUserDto);
    }

    @Override
    public SysUser getById(String id) {
        return sysUserMapper.selectById(id);
    }

//    @Override
//    public List<SysUser> getList(SysUserQuery query) {
//        return sysUserDao.getList(query);
//    }

   /* public SysUserDTO getByUsername(String username) {
        SysUserExample example = new SysUserExample();
        example.createCriteria().andUsernameEqualTo(username);
        List<SysUser> userList = sysUserMapper.selectByExample(example);
        if (userList != null && userList.size() > 0) {
            return userList.get(0);
        }
        return null;
    }*/
}
