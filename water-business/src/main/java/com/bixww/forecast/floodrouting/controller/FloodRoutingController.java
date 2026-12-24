package com.bixww.forecast.floodrouting.controller;

import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.floodrouting.query.FloodRoutingQuery;
import com.bixww.forecast.floodrouting.service.FloodRoutingService;
import com.bixww.common.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 多电站河道洪水传播控制器。
 */
@RestController
@RequestMapping("/forecast/floodRouting")
public class FloodRoutingController {

    @Autowired
    private FloodRoutingService floodRoutingService;

    /**
     * 执行多电站河道洪水传播演算。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     * @param query 查询参数（含 adjustParams、timeStepMinutes）
     * @return com.bixww.common.vo.CommonResult
     */
    @PostMapping("/engine/route")
    public CommonResult<List<CascadeResultDTO>> route(@RequestBody FloodRoutingQuery query) {
        return CommonResult.success(floodRoutingService.route(query));
    }
}