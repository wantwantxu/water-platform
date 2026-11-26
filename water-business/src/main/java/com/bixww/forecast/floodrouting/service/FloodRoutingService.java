package com.bixww.forecast.floodrouting.service;

import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.floodrouting.query.FloodRoutingQuery;

import java.util.List;

/**
 * 多电站河道洪水传播服务接口。
 */
public interface FloodRoutingService {
    /**
     * 执行多电站河道洪水传播计算。
     *
     * @author 徐旺旺
     * @since 2026/4/10 00:00
     * @param query 查询参数
     * @return java.util.List<com.bixww.forecast.cascade.dto.CascadeResultDTO>
     */
    List<CascadeResultDTO> route(FloodRoutingQuery query);
}