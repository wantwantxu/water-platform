package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.dao.SysUsersDeptsDao;
import com.bixww.auth.sys.mapper.SysUsersDeptsMapper;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.model.SysUsersDepts;
import com.bixww.auth.sys.service.SysUsersDeptsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author water-platform
 * @description sys_users_deptsServiceImpl
 * @date 2020-05-10 23:37:11
 */
@Service
public class SysUsersDeptsServiceImpl implements SysUsersDeptsService {
    @Autowired
    private SysUsersDeptsMapper sysUsersDeptsMapper;
    @Autowired
    private SysUsersDeptsDao sysUsersDeptsDao;

    @Override
    public List<SysUsersDepts> listByUserId(String userId) {
        return sysUsersDeptsMapper.listByUserId(userId);
    }

    /**
     * 根据部门ID查询用户列表
     */
    @Override
    public List<SysUser> listUsersByDeptId(String deptId) {
        if (deptId == null || deptId.isEmpty()) return Collections.emptyList();
        return sysUsersDeptsDao.listUsersWithDept(deptId);
    }

    /**
     * 创建
     */
    @Override
    public int insert(SysUsersDepts sysUsersDepts) {
        return sysUsersDeptsMapper.insert(sysUsersDepts);
    }

    @Override
    public int deleteByUserId(String userId) {
        return sysUsersDeptsMapper.deleteByUserId(userId);
    }

    /**
     * 删除
     */
    @Override
    public int delete(SysUsersDepts sysUsersDepts) {
        return sysUsersDeptsMapper.deleteById(sysUsersDepts.getId());
    }

    @Override
    public int deleteById(String id) {
        return sysUsersDeptsMapper.deleteById(id);
    }

    @Override
    public int update(SysUsersDepts sysUsersDepts) {
        return sysUsersDeptsMapper.updateById(sysUsersDepts);
    }
}
