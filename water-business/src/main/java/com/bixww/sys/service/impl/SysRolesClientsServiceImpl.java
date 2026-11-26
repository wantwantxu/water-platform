package com.bixww.sys.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.sys.dao.SysRolesClientsDao;
import com.bixww.sys.dto.SysRolesClientsDto;
import com.bixww.sys.mapper.SysRolesClientsMapper;
import com.bixww.sys.model.SysRolesClients;
import com.bixww.sys.model.SysRolesStations;
import com.bixww.sys.query.SysRolesClientsQuery;
import com.bixww.sys.service.SysRolesClientsService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 角色部门关联ServiceImpl
 * @author water-platform
 * @date 2020-05-06 10:50:14
 */
@Service
public class SysRolesClientsServiceImpl implements SysRolesClientsService {
	@Autowired
	private SysRolesClientsMapper mapper;

	@Autowired
	private SysRolesClientsDao sysRolesClientsDao;
	/**
	 * 获取所有，不分页
	 */
	@Override
	public List<SysRolesClientsDto> list(SysRolesClientsQuery query){
		return sysRolesClientsDao.list(query);
	}

	/**
	 * 创建
     * @param query
     */
	@Override
	public int insert(SysRolesClientsQuery query){
		String clientId = query.getClientId();
		String roleId = query.getRoleId();
		QueryWrapperX<SysRolesClients> wrapperX = new QueryWrapperX<>();
		wrapperX.eqIfPresent("CLIENT_ID",clientId);
		wrapperX.eqIfPresent("ROLE_ID",roleId);
		List<SysRolesClients> sysRolesClients = mapper.selectList(wrapperX);
		if (sysRolesClients.size()>0){
			return 0;
		}
		return mapper.insert(new SysRolesClients(roleId,clientId));
	}


	@Override
	public int delete(SysRolesClientsQuery query) {
		QueryWrapper<SysRolesClients> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ROLE_ID",query.getRoleId());
		queryWrapper.eq("CLIENT_ID",query.getClientId());
		return mapper.delete(queryWrapper);
	}

	@Override
	public int deleteMultiple(ArrayList<SysRolesClientsQuery> list) {
		int deleteNum = 0;
		if (CollectionUtils.isNotEmpty(list)){
			for (SysRolesClientsQuery query: list){
				deleteNum += delete(query);
			}
			return deleteNum;
		}
		return 0;
	}

}
