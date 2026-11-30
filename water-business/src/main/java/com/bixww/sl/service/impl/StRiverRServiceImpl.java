package com.bixww.sl.service.impl;

import com.bixww.xcommon.cache.HotCacheService;
import com.bixww.xcommon.util.HotKeyUtils;
import com.bixww.sl.dao.StRiverRDao;
import com.bixww.sl.dto.*;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.sl.service.StRiverRService;
import com.bixww.sl.util.SqlSortUtils;
import com.bixww.sl.util.TimeRangeDefaultUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 水文站水情数据服务实现类
 * 提供单站/多站水情查询、统计、分页和批量插入更新功能
 */
@Service
public class StRiverRServiceImpl implements StRiverRService {
	private static final String NS_RIVER_LATEST = "river_latest";

	private final StRiverRDao dao;
	private final HotCacheService hotCacheService;

	public StRiverRServiceImpl(StRiverRDao dao, HotCacheService hotCacheService) {
		this.dao = dao;
		this.hotCacheService = hotCacheService;
	}

	@Override
	public List<StRiverRDto> listHistoricalData(RiverQueryParam param) {
		return dao.listHistoricalData(TimeRangeDefaultUtils.fillDefaultTimeRange(
				param,
				RiverQueryParam::new,
				RiverQueryParam::getStartDate,
				RiverQueryParam::setStartDate,
				RiverQueryParam::getEndDate,
				RiverQueryParam::setEndDate
		));
	}

	/**
	 * 获取多站的最新水情数据
	 *
	 * @param param 查询参数，包含站号、时间范围等
	 * @return 最新水情数据对象，如果无数据返回 null
	 */
	public List<StRiverRDto> listLatestWaterByStation(RiverQueryParam param) {
		RiverQueryParam normalized = TimeRangeDefaultUtils.fillDefaultTimeRange(
				param,
				RiverQueryParam::new,
				RiverQueryParam::getStartDate,
				RiverQueryParam::setStartDate,
				RiverQueryParam::getEndDate,
				RiverQueryParam::setEndDate
		);
		normalized.setOrderBy(SqlSortUtils.normalizeColumn(normalized.getOrderBy(),
				"stcd", "stnm", "tm", "z", "q", "lgtd", "lttd",
				"s.stcd", "s.stnm", "s.lgtd", "s.lttd", "r.tm", "r.z", "r.q"));
		normalized.setOrderType(SqlSortUtils.normalizeDirection(normalized.getOrderType()));

		String key = buildLatestKey(normalized);
		List<StRiverRDto> result = hotCacheService.getOrLoad(
				NS_RIVER_LATEST,
				key,
				new TypeReference<List<StRiverRDto>>() {},
				() -> dao.listLatestWaterByStation(normalized)
		);
		return result == null ? Collections.emptyList() : result;
	}

	/**
	 * 批量插入或更新水情数据
	 * 对 PostgreSQL 支持 ON CONFLICT 更新
	 *
	 * @param list 水情数据列表
	 * @return 成功插入或更新的记录数
	 */
	public int saveOrUpdateBatch(List<StRiverRDto> list) {
		if (list == null || list.isEmpty()) return 0;
		int affected = dao.saveOrUpdateBatch(list);
		if (affected > 0) {
			hotCacheService.bumpNamespaceVersion(NS_RIVER_LATEST);
		}
		return affected;
	}

	private String buildLatestKey(RiverQueryParam param) {
		String raw = new StringBuilder(128)
				.append("scope=").append(HotKeyUtils.dataScope())
				.append("|stcd=").append(HotKeyUtils.sortedJoin(param.getStcdList()))
				.append("|sttp=").append(HotKeyUtils.sortedJoin(param.getSttpList()))
				.append("|stnm=").append(HotKeyUtils.val(param.getStnm()))
				.append("|start=").append(HotKeyUtils.val(param.getStartDate()))
				.append("|end=").append(HotKeyUtils.val(param.getEndDate()))
				.append("|orderBy=").append(HotKeyUtils.val(param.getOrderBy()))
				.append("|orderType=").append(HotKeyUtils.val(param.getOrderType()))
				.append("|pageNum=").append(HotKeyUtils.val(param.getPageNum()))
				.append("|pageSize=").append(HotKeyUtils.val(param.getPageSize()))
				.toString();
		return HotKeyUtils.digest(raw);
	}

}
