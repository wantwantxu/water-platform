package com.bixww.forecast.stationstatus.service;

import com.bixww.forecast.stationstatus.dto.StationDataStatusDTO;
import com.bixww.forecast.stationstatus.query.StationDataStatusQuery;

import java.util.List;

/**
 * 电站数据存在状态服务接口。
 */
public interface StationDataStatusService {
    /**
     * 查询电站近时段内是否存在实测数据。
     *
     * @author 徐旺旺
     * @since 2026/4/10 00:00
     * @param query 查询参数
     * @return java.util.List
     */
    List<StationDataStatusDTO> getStationDataStatus(StationDataStatusQuery query);
}