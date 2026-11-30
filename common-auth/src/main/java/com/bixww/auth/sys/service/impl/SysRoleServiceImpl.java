package com.bixww.auth.sys.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.auth.sys.convert.SysRoleConvert;
import com.bixww.auth.sys.dao.SysRoleDao;
import com.bixww.auth.sys.dto.SysRoleDto;
import com.bixww.auth.sys.mapper.SysMenuMapper;
import com.bixww.auth.sys.mapper.SysRoleMapper;
import com.bixww.auth.sys.mapper.SysRolesMenusMapper;
import com.bixww.auth.sys.model.SysMenu;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.model.SysRolesMenus;
import com.bixww.auth.sys.query.SysRoleQuery;
import com.bixww.auth.sys.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @description 角色表ServiceImpl
 * @author water-platform
 * @date 2020-04-21 15:41:29
 */
@Service
public class SysRoleServiceImpl implements SysRoleService{
	@Autowired
	private SysRoleMapper sysRoleMapper;
	@Autowired
	private SysRoleDao sysRoleDao;

	@Autowired
	private SysRolesMenusMapper sysRolesMenusMapper;

	@Autowired
	private SysMenuMapper sysMenuMapper;
	/**
	 * 获取所有
	 * @return
	 */
	@Override
	public List<SysRole> list(SysRoleQuery query){
		List<SysRole> list = sysRoleMapper.list(query);
//		List<SysRoleDto> roleDtos  = list.stream()
//				.map(m -> new SysRoleDto(m.getId(), m.getName(), m.getDescription(), m.getDataScope(), m.getCreateDate(),
//						m.getModifiedDate())).collect(Collectors.toList());
//		for (int i = 0; i < list.size(); i++) {
//			List<SysMenu> sysMenus = new ArrayList<>();
//			//获取角色role_id
//			String id = list.get(i).getId();
//			List<SysRolesMenus> sysRolesMenus = sysRolesMenusMapper.
//					selectList(new QueryWrapper<SysRolesMenus>().eq("role_id", id));
//			for (int i1 = 0; i1 < sysRolesMenus.size(); i1++) {
//				//拿到菜单id
//				String menuId = sysRolesMenus.get(i1).getMenuId();
//				SysMenu sysMenu = sysMenuMapper.selectOne(new QueryWrapper<SysMenu>().eq("ID", menuId));
//				sysMenus.add(sysMenu);
//			}
//			roleDtos.get(i).setChildren(sysMenus);
//		}
		return list;
	}

	/**
	 * 创建
	 */
	@Override
	public int insert(SysRoleDto sysRoleDTO){
		return sysRoleMapper.insert(SysRoleConvert.INSTANCE.convert(sysRoleDTO));
	}

	/**
	 * 删除
	 */
	@Override
	public int delete(SysRoleQuery query) {
		return sysRoleMapper.deleteById(query.getId());
	}

	/**
	 *删除多项
	 */
	@Override
	public int deleteMultiple(ArrayList<String> roleList) {
		int result = sysRoleMapper.deleteMultiple(roleList);
		return result;
	}

	/**
	 * 修改
	 */
	@Override
	public int update(SysRoleDto sysRoleDTO){
		return sysRoleMapper.updateById(SysRoleConvert.INSTANCE.convert(sysRoleDTO));
	}


}
