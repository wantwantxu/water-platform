package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.mapper.SysRolesBaseLayersMapper;
import com.bixww.auth.sys.model.SysRolesBaseLayers;
import com.bixww.auth.sys.service.SysRolesBaseLayersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 角色-底图关联ServiceImpl
 */
@Service
public class SysRolesBaseLayersServiceImpl implements SysRolesBaseLayersService {

    @Autowired
    private SysRolesBaseLayersMapper sysRolesBaseLayersMapper;

    @Override
    public List<SysRolesBaseLayers> list(String roleId) {
        return sysRolesBaseLayersMapper.list(roleId);
    }

    @Override
    public int insert(SysRolesBaseLayers sysRolesBaseLayers) {
        return sysRolesBaseLayersMapper.insert(sysRolesBaseLayers);
    }

    @Override
    public int delete(String id) {
        return sysRolesBaseLayersMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(String roleId, List<Long> baseLayerIds) {
        // 先删除该角色的所有底图关联
        deleteByRoleId(roleId);
        // 再批量插入新的关联
        int count = 0;
        for (Long baseLayerId : baseLayerIds) {
            SysRolesBaseLayers rbl = new SysRolesBaseLayers();
            rbl.setId(UUID.randomUUID().toString().replace("-", ""));
            rbl.setRoleId(roleId);
            rbl.setBaseLayerId(baseLayerId);
            sysRolesBaseLayersMapper.insert(rbl);
            count++;
        }
        return count;
    }

    @Override
    public int deleteByRoleId(String roleId) {
        List<SysRolesBaseLayers> existing = sysRolesBaseLayersMapper.list(roleId);
        int count = 0;
        for (SysRolesBaseLayers rbl : existing) {
            count += sysRolesBaseLayersMapper.deleteById(rbl.getId());
        }
        return count;
    }
}
