package com.bixww.auth.sys.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.auth.sys.dao.SysRolesStationsDao;
import com.bixww.auth.sys.dto.SysRolesStationsDto;
import com.bixww.auth.sys.mapper.SysRolesStationsMapper;
import com.bixww.auth.sys.model.SysRolesStations;
import com.bixww.auth.sys.query.SysRolesStationsQuery;
import com.bixww.auth.sys.service.SysRolesStationsService;
import com.bixww.xcommon.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 角色部门关联ServiceImpl
 * @author water-platform
 * @date 2020-05-06 10:50:14
 */
@Service
public class SysRolesStationsServiceImpl implements SysRolesStationsService {
	@Autowired
	private SysRolesStationsMapper sysRolesStationsMapper;
	@Autowired
	private SysRolesStationsDao sysRolesStationsDao;
	/**
	 * 获取所有，不分页
	 */
	@Override
	public List<SysRolesStationsDto> list(SysRolesStationsQuery sysRolesStationsQuery){
		return sysRolesStationsDao.list(sysRolesStationsQuery);
	}

	@Override
	@Transactional
	public Integer update(SysRolesStationsQuery query) {
		String stcd = query.getStcd();
		String roleId = query.getRoleId();
		//根据id修改角色测站表
		UpdateWrapper<SysRolesStations> updateWrapper = new UpdateWrapper<>();
		updateWrapper.eq("ROLE_ID",query.getId());
		int i = sysRolesStationsMapper.update(new SysRolesStations(query.getRoleId(), query.getStcd()),updateWrapper);
		return i;
	}


	/**
	 * 创建
	 */
	@Override
	@Transactional
	public Integer insert(SysRolesStationsQuery query){
		Integer sum = 0;
		List<String> stcdList = query.getStcdList();
		ArrayList<SysRolesStations> sysRolesStations = new ArrayList<>();
		if (stcdList != null && stcdList.size()>0 ){
			List<SysRolesStations> list = sysRolesStationsMapper.list(query.getRoleId());
			if (list.size()>0){
				sysRolesStationsMapper.deleteById(query.getRoleId());
			}
			for (String s: stcdList){
				sysRolesStations.add(new SysRolesStations(query.getRoleId(),s));
			}
			Integer integer = sysRolesStationsDao.insertAll(sysRolesStations);
			return integer;
		}
		this.delete(query);
		sum += sysRolesStationsMapper.insert(new SysRolesStations(query.getRoleId(), query.getStcd()));
		return sum;
	}

	/**
	 * 删除
	 */
	@Override
	@Transactional
	public Integer delete(SysRolesStationsQuery query) {
		QueryWrapper<SysRolesStations> stationsQueryWrapper = new QueryWrapper<>();
		stationsQueryWrapper.eq("ROLE_ID",query.getRoleId());
		stationsQueryWrapper.eq("STCD",query.getStcd());
		return sysRolesStationsMapper.delete(stationsQueryWrapper);
	}

	@Override
	public Integer deleteMultiple(ArrayList<SysRolesStationsQuery> list) {
		int deleteNum = 0;
		if (CollectionUtils.isNotEmpty(list)){
			for (SysRolesStationsQuery query: list){
				deleteNum += delete(query);
			}
			return deleteNum;
		}
		return 0;
	}

}
