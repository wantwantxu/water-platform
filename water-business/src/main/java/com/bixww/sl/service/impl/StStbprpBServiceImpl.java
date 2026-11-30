package com.bixww.sl.service.impl;

import com.bixww.sl.dao.StStbprpBDao;
import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;
import com.bixww.sl.service.StStbprpBService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StStbprpBServiceImpl implements StStbprpBService {

	private final StStbprpBDao stStbprpBDao;

	public StStbprpBServiceImpl(StStbprpBDao stStbprpBDao) {
		this.stStbprpBDao = stStbprpBDao;
	}

	@Override
	public StStbprpB get(String stcd) {
		return stStbprpBDao.selectByStcd(stcd);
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
		if (get(stcd) == null) {
			return 0;
		}
		return stStbprpBDao.deleteByStcd(stcd);
	}

	@Override
	public int update(StStbprpB record) {
		if (get(record.getStcd()) == null) {
			return 0;
		}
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
