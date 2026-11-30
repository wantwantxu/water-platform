package com.bixww.sl.service.impl;

import com.bixww.sl.dao.StSoilRDao;
import com.bixww.sl.dto.*;
import com.bixww.sl.mapper.StSoilRMapper;
import com.bixww.sl.query.StSoilRQuery;
import com.bixww.sl.service.StSoilRService;
import com.bixww.sl.util.SqlSortUtils;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @description 降水量表ServiceImpl
 * @author water-platform
 * @date 2021-03-20 10:09:17
 */
@Service
public class StSoilRServiceImpl implements StSoilRService {
	@Autowired
	private StSoilRMapper stSoilRMapper;
	@Autowired
	private StSoilRDao stSoilRDao;

	@Override
	public List<StSoilRDto> listNew(StSoilRQuery query) {
		String startDate = query.getStartDate();
		String endDate = query.getEndDate();
		if(StringUtils.isBlank(startDate)){
			query.setStartDate(DateUtils.formatDateTime(DateUtils.getDay8h(DateUtils.yesterday())));
		}
		if(StringUtils.isBlank(endDate)){
			query.setEndDate(DateUtils.formatDateTime(new Date()));
		}
		normalizeSort(query, true);
		return stSoilRDao.listNew(query);
	}

	/**
	 * 条件查询
	 */
	public List<StSoilRDto> list(StSoilRQuery query){
		String startDate = query.getStartDate();
		String endDate = query.getEndDate();
		if(StringUtils.isBlank(startDate)){
			query.setStartDate(DateUtils.formatDateTime(DateUtils.getDay8h(DateUtils.yesterday())));
		}
		if(StringUtils.isBlank(endDate)){
			query.setEndDate(DateUtils.formatDateTime(new Date()));
		}
		normalizeSort(query, false);
		return stSoilRDao.list(query);
	}

	private void normalizeSort(StSoilRQuery query, boolean latest) {
		String stationPrefix = latest ? "c." : "stbprp.";
		String valuePrefix = latest ? "n." : "soil.";
		query.setOrderBy(SqlSortUtils.normalizeColumn(query.getOrderBy(),
				stationPrefix + "stcd", stationPrefix + "stnm", stationPrefix + "sttp",
				stationPrefix + "lgtd", stationPrefix + "lttd", valuePrefix + "tm",
				valuePrefix + "slm10", valuePrefix + "slm20", valuePrefix + "slm30",
				valuePrefix + "slm40", valuePrefix + "slm60", valuePrefix + "slm80"));
		query.setOrderType(SqlSortUtils.normalizeDirection(query.getOrderType()));
	}
}
