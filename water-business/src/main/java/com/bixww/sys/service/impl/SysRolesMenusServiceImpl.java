package com.bixww.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.sys.dao.SysRolesMenusDao;
import com.bixww.sys.mapper.SysRolesMenusMapper;
import com.bixww.sys.model.SysRolesMenus;
import com.bixww.sys.service.SysRolesMenusService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author water-platform
 * @description 角色菜单关联ServiceImpl
 * @date 2020-05-06 11:01:03
 */
@Service
public class SysRolesMenusServiceImpl implements SysRolesMenusService {
    @Autowired
    private SysRolesMenusMapper sysRolesMenusMapper;
    @Autowired
    private SysRolesMenusDao sysRolesMenusDao;


    @Override
    public List<SysRolesMenus> list(String roleId) {
        return sysRolesMenusMapper.list(roleId);
    }

    @Override
    public List<SysRolesMenus> listByRoleId(String roleId) {
        return sysRolesMenusMapper.selectList(new QueryWrapperX<SysRolesMenus>().eqIfPresent("role_id",roleId));
    }

    /**
     * 创建
     */
    @Override
    public int insert(SysRolesMenus sysRolesMenus) {
        return sysRolesMenusMapper.insert(sysRolesMenus);
    }

    /**
     * 删除角色的所有菜单映射（按 role_id 删全量，非按 PK 删单条）
     */
    @Override
    public int delete(String roleId) {
        return sysRolesMenusMapper.delete(new QueryWrapper<SysRolesMenus>().eq("role_id", roleId));
    }

    @Transactional
    @Override
    public int insertList(List<SysRolesMenus> sysRolesMenus) {
        if (sysRolesMenus == null || sysRolesMenus.isEmpty()) {
            return 0; // 空列表不崩溃（前端取消所有菜单时发送 []）
        }
        String roleId = sysRolesMenus.get(0).getRoleId();
        sysRolesMenusMapper.delete(new QueryWrapper<SysRolesMenus>().eq("role_id", roleId));
        return sysRolesMenusDao.insertList(sysRolesMenus);
    }
}
