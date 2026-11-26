package com.bixww.sl.service.impl;


import com.bixww.sl.convert.StPstatRConvert;
import com.bixww.sl.dto.StPstatRDto;
import com.bixww.sl.mapper.StPstatRMapper;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StPstatRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description 降水量统计表ServiceImpl
 * @author water-platform
 * @date 2021-03-20 10:12:18
 */
@Service
public class StPstatRServiceImpl implements StPstatRService{
	@Autowired
	private StPstatRMapper stPstatRMapper;
	/**
	 * 条件查询
	 */
	public List<StPstatRDto> list(StQuery stQuery){
		return StPstatRConvert.INSTANCE.convert(stPstatRMapper.list(stQuery));
	}

	/**
	 * 创建
	 */
	public int insertStPstatR(StPstatRDto stPstatRDto){
		return stPstatRMapper.insert(StPstatRConvert.INSTANCE.convert(stPstatRDto));
	}

	/**
	* 删除
	*/
	@Override
	public int delete(StQuery stQuery){
		return stPstatRMapper.deleteById(stQuery.getStcd());
	}

	/**
	 * 修改
	 */
	public int update(StPstatRDto stPstatRDto){
		return stPstatRMapper.updateById(StPstatRConvert.INSTANCE.convert(stPstatRDto));
	}
}
