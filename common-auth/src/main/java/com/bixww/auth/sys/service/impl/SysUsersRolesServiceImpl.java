package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.dao.SysUsersRolesDao;
import com.bixww.auth.sys.mapper.SysUsersRolesMapper;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.auth.sys.service.SysUsersRolesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 用户角色关联ServiceImpl
 */
@Service
public class SysUsersRolesServiceImpl implements SysUsersRolesService {

    @Autowired
    private SysUsersRolesMapper sysUsersRolesMapper;
    @Autowired
    private SysUsersRolesDao sysUsersRolesDao;

    @Override
    public List<SysUsersRoles> listByUserId(String userId) {
        return sysUsersRolesMapper.list(userId);
    }

    @Override
    public int insert(SysUsersRoles sysUsersRoles) {
        return sysUsersRolesMapper.insert(sysUsersRoles);
    }

    @Override
    public int delete(String userId) {
        return sysUsersRolesMapper.deleteById(userId);
    }

    @Override
    public int deleteByUserId(String userId) {
        return sysUsersRolesMapper.deleteByUserId(userId);
    }

    @Override
    public int deleteById(String id) {
        return sysUsersRolesMapper.deleteById(id);
    }

    @Override
    public int update(SysUsersRoles sysUsersRoles) {
        return sysUsersRolesMapper.updateById(sysUsersRoles);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(String userId, List<String> roleIds) {
        // 先删除该用户的所有角色关联
        sysUsersRolesMapper.deleteByUserId(userId);
        // 再批量插入新的关联
        int count = 0;
        for (String roleId : roleIds) {
            SysUsersRoles ur = new SysUsersRoles();
            ur.setId(UUID.randomUUID().toString().replace("-", ""));
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            sysUsersRolesMapper.insert(ur);
            count++;
        }
        return count;
    }
}
