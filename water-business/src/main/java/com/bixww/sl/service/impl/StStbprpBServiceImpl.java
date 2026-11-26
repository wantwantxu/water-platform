package com.bixww.sl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.sl.dao.StStbprpBDao;
import com.bixww.sl.mapper.StStbprpBMapper;
import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;
import com.bixww.sl.service.StStbprpBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StStbprpBServiceImpl implements StStbprpBService {

	private final StStbprpBDao stStbprpBDao;

	@Autowired
	private StStbprpBMapper stStbprpBMapper;

	public StStbprpBServiceImpl(StStbprpBDao stStbprpBDao) {
		this.stStbprpBDao = stStbprpBDao;
	}

	@Override
	public StStbprpB get(String stcd) {
		LambdaQueryWrapper<StStbprpB> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(StStbprpB::getStcd, stcd);
		return stStbprpBMapper.selectOne(queryWrapper);
	}

	@Override
	public List<StStbprpB> listByKeyword(String keyword) {
		return stStbprpBDao.listByKeyword(keyword);
	}


	@Override
	public int insert(StStbprpB record) {
		return stStbprpBDao.insert(record);
	}

	@Override
	public int insertBatch(List<StStbprpB> list) {
		return stStbprpBDao.insertBatch(list);
	}

	@Override
	public int deleteByStcd(String stcd) {
		return stStbprpBDao.deleteByStcd(stcd);
	}

	@Override
	public int update(StStbprpB record) {
		return stStbprpBDao.update(record);
	}

	@Override
	public List<StStbprpB> list(StationQuery query) {
		return stStbprpBDao.list(query);
	}

	@Override
	public List<StStbprpB> listAll() {
		return stStbprpBDao.listAll();
	}
}
