package com.bixww.stats.service.impl;

import com.bixww.sl.dao.StRiverRDao;
import com.bixww.sl.dto.RiverStationAlertDto;
import com.bixww.sl.dto.StRiverRDto;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.stats.dao.RiverStatsDao;
import com.bixww.stats.service.RiverStatsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 水文站水情数据服务实现类
 * 提供单站/多站水情查询、统计、分页和批量插入更新功能
 */
@Service
public class RiverStatsServiceImpl implements RiverStatsService {

	private final RiverStatsDao dao;

	public RiverStatsServiceImpl(RiverStatsDao dao) {
		this.dao = dao;
	}

	/**
	 * 获取水位超过警戒水位的站点信息
	 *
	 * @param param 查询参数，可指定时间范围、站号或站类型
	 * @return 超警戒水位站点列表
	 */
	public List<RiverStationAlertDto> listExceedWarning(RiverQueryParam param) {
		return dao.listExceedWarning(param);
	}

	/**
	 * 获取水位超过保证水位的站点信息
	 *
	 * @param param 查询参数，可指定时间范围、站号或站类型
	 * @return 超保证水位站点列表
	 */
	public List<RiverStationAlertDto> listExceedGuarantee(RiverQueryParam param) {
		return dao.listExceedGuarantee(param);
	}
	/**
	 * 获取指定站的最小水位
	 *
	 * @param param 查询参数，需包含站号，可指定时间范围
	 * @return 最小水位值，如果无数据返回 null
	 */
	public BigDecimal getMinZ(RiverQueryParam param) {
		return dao.getMinZ(param);
	}

	/**
	 * 获取指定站的最大水位
	 *
	 * @param param 查询参数，需包含站号，可指定时间范围
	 * @return 最大水位值，如果无数据返回 null
	 */
	public BigDecimal getMaxZ(RiverQueryParam param) {
		return dao.getMaxZ(param);
	}
}
