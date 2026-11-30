package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.mapper.SysRolesSystemsMapper;
import com.bixww.auth.sys.model.SysRolesSystems;
import com.bixww.auth.sys.service.SysRolesSystemsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 角色-系统关联ServiceImpl
 */
@Service
public class SysRolesSystemsServiceImpl implements SysRolesSystemsService {

    @Autowired
    private SysRolesSystemsMapper sysRolesSystemsMapper;

    @Override
    public List<SysRolesSystems> list(String roleId) {
        return sysRolesSystemsMapper.list(roleId);
    }

    @Override
    public int insert(SysRolesSystems sysRolesSystems) {
        return sysRolesSystemsMapper.insert(sysRolesSystems);
    }

    @Override
    public int delete(String id) {
        return sysRolesSystemsMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(String roleId, List<String> systemIds) {
        // 先删除该角色的所有系统关联
        deleteByRoleId(roleId);
        // 再批量插入新的关联
        int count = 0;
        for (String systemId : systemIds) {
            SysRolesSystems rs = new SysRolesSystems();
            rs.setId(UUID.randomUUID().toString().replace("-", ""));
            rs.setRoleId(roleId);
            rs.setSystemId(systemId);
            sysRolesSystemsMapper.insert(rs);
            count++;
        }
        return count;
    }

    @Override
    public int deleteByRoleId(String roleId) {
        List<SysRolesSystems> existing = sysRolesSystemsMapper.list(roleId);
        int count = 0;
        for (SysRolesSystems rs : existing) {
            count += sysRolesSystemsMapper.deleteById(rs.getId());
        }
        return count;
    }
}
