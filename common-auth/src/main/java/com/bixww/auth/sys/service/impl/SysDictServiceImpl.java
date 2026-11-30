package com.bixww.auth.sys.service.impl;


import com.bixww.auth.sys.convert.SysDictConvert;
import com.bixww.auth.sys.dao.SysDictDao;
import com.bixww.auth.sys.dto.SysDictDto;
import com.bixww.auth.sys.mapper.SysDictMapper;
import com.bixww.auth.sys.model.SysDict;
import com.bixww.auth.sys.query.SysDictQuery;
import com.bixww.auth.sys.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description 系统字典表ServiceImpl
 * @author water-platform
 * @date 2020-04-23 11:56:41
 */
@Service
public class SysDictServiceImpl implements SysDictService{
	@Autowired
	private SysDictMapper sysDictMapper;
	@Autowired
	private SysDictDao sysDictDao;
	/**
	 * 获取所有
	 */
	@Override
	public List<SysDict> list(SysDictQuery query){
		return sysDictMapper.list(query);
	}

	/**
	 * 创建
	 */
	@Override
	public int insert(SysDictDto sysDictDTO){
		return sysDictMapper.insert(SysDictConvert.INSTANCE.convert(sysDictDTO));
	}

	/**
	 * 删除
	 */
	@Override
	public int delete(SysDictQuery query) {
		return sysDictMapper.deleteById(query.getId());
	}

	/**
	 *删除多项
	 */
	@Override
	public int deleteMultiple(ArrayList<String> dictList) {
		int result = sysDictMapper.deleteMultiple(dictList);
		return result;
	}

    @Override
    public Map<String, List<SysDict>> getDictMap(SysDictQuery query) {
		List<SysDict> sysDicts = sysDictMapper.list(query);
		return sysDicts.stream().
				collect(Collectors.groupingBy(SysDict::getDictType));
    }


    /**
	 * 修改
	 */
	@Override
	public int update(SysDictDto sysDictDTO){
		return sysDictMapper.updateById(SysDictConvert.INSTANCE.convert(sysDictDTO));
	}
}
