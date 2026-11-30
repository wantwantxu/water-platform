package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.mapper.SysRolesLayersMapper;
import com.bixww.auth.sys.model.SysRolesLayers;
import com.bixww.auth.sys.service.SysRolesLayersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 角色-图层关联ServiceImpl
 */
@Service
public class SysRolesLayersServiceImpl implements SysRolesLayersService {

    @Autowired
    private SysRolesLayersMapper sysRolesLayersMapper;

    @Override
    public List<SysRolesLayers> list(String roleId) {
        return sysRolesLayersMapper.list(roleId);
    }

    @Override
    public int insert(SysRolesLayers sysRolesLayers) {
        return sysRolesLayersMapper.insert(sysRolesLayers);
    }

    @Override
    public int delete(String id) {
        return sysRolesLayersMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(String roleId, List<Long> layerIds) {
        // 先删除该角色的所有图层关联
        deleteByRoleId(roleId);
        // 再批量插入新的关联
        int count = 0;
        for (Long layerId : layerIds) {
            SysRolesLayers rl = new SysRolesLayers();
            rl.setId(UUID.randomUUID().toString().replace("-", ""));
            rl.setRoleId(roleId);
            rl.setLayerId(layerId);
            sysRolesLayersMapper.insert(rl);
            count++;
        }
        return count;
    }

    @Override
    public int deleteByRoleId(String roleId) {
        List<SysRolesLayers> existing = sysRolesLayersMapper.list(roleId);
        int count = 0;
        for (SysRolesLayers rl : existing) {
            count += sysRolesLayersMapper.deleteById(rl.getId());
        }
        return count;
    }
}
