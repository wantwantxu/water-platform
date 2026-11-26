package com.bixww.sl.service.impl;


import com.bixww.sl.convert.StRvfcchBConvert;
import com.bixww.sl.dao.StRvfcchBDao;
import com.bixww.sl.dto.StRvfcchBDto;
import com.bixww.sl.mapper.StRvfcchBMapper;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.service.StRvfcchBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description 最新上报数据ServiceImpl
 * @author water-platform
 * @date 2021-03-20 10:09:17
 */
@Service
public class StRvfcchBServiceImpl implements StRvfcchBService {
	@Autowired
	private StRvfcchBMapper stRvfcchBMapper;

	@Autowired
	private StRvfcchBDao stRvfcchBDao;


	/**
	 * 条件查询
	 */
	public StRvfcchBDto get(String stcd){
		return StRvfcchBConvert.INSTANCE.convert(stRvfcchBMapper.get(stcd));
	}
	/**
	 * 条件查询
	 */
	public List<StRvfcchBDto> list(StationTimeSeriesQuery stationTimeSeriesQuery){
		return StRvfcchBConvert.INSTANCE.convert(stRvfcchBMapper.list(stationTimeSeriesQuery));
	}

	/**
	 * 创建
	 */
	public int insertStRvfcchB(StRvfcchBDto stRvfcchBDTO){
		return stRvfcchBMapper.insert(StRvfcchBConvert.INSTANCE.convert(stRvfcchBDTO));
	}

	/**
	 * 删除
	 */
	@Override
	public int delete(String stcd){
		return stRvfcchBMapper.deleteById(stcd);
	}

	/**
	 * 修改
	 */
	public int update(StRvfcchBDto stRvfcchBDTO){
		return stRvfcchBMapper.updateById(StRvfcchBConvert.INSTANCE.convert(stRvfcchBDTO));
	}
}
