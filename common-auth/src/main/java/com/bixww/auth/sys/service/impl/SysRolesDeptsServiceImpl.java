package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.mapper.SysRolesDeptsMapper;
import com.bixww.auth.sys.model.SysRolesDepts;
import com.bixww.auth.sys.service.SysRolesDeptsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 角色部门关联ServiceImpl
 */
@Service
public class SysRolesDeptsServiceImpl implements SysRolesDeptsService {

    @Autowired
    private SysRolesDeptsMapper sysRolesDeptsMapper;

    @Override
    public List<SysRolesDepts> list(String roleId) {
        return sysRolesDeptsMapper.list(roleId);
    }

    @Override
    public int insert(SysRolesDepts sysRolesDepts) {
        return sysRolesDeptsMapper.insert(sysRolesDepts);
    }

    @Override
    public int delete(String id) {
        return sysRolesDeptsMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(String roleId, List<String> deptIds) {
        // 先删除该角色的所有部门关联
        deleteByRoleId(roleId);
        // 再批量插入新的关联
        int count = 0;
        for (String deptId : deptIds) {
            SysRolesDepts rd = new SysRolesDepts();
            rd.setId(UUID.randomUUID().toString().replace("-", ""));
            rd.setRoleId(roleId);
            rd.setDeptId(deptId);
            sysRolesDeptsMapper.insert(rd);
            count++;
        }
        return count;
    }

    @Override
    public int deleteByRoleId(String roleId) {
        List<SysRolesDepts> existing = sysRolesDeptsMapper.list(roleId);
        int count = 0;
        for (SysRolesDepts rd : existing) {
            count += sysRolesDeptsMapper.deleteById(rd.getId());
        }
        return count;
    }
}
