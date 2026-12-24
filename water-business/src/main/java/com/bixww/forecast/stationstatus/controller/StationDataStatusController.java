package com.bixww.forecast.stationstatus.controller;

import com.bixww.forecast.stationstatus.dto.StationDataStatusDTO;
import com.bixww.forecast.stationstatus.query.StationDataStatusQuery;
import com.bixww.forecast.stationstatus.service.StationDataStatusService;
import com.bixww.common.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 电站数据存在状态控制器。
 */
@RestController
@RequestMapping("/forecast/stationData")
public class StationDataStatusController {
    @Autowired
    private StationDataStatusService stationDataStatusService;

    /**
     * 查询电站近时段内是否存在实测数据。D
     *
     * @author 徐旺旺
     * @since 2026/4/10 00:00
     * @param query 查询参数
     * @return com.bixww.common.vo.CommonResult
     */
    @GetMapping("/status")
    public CommonResult<List<StationDataStatusDTO>> getStationDataStatus(StationDataStatusQuery query) {
        return CommonResult.success(stationDataStatusService.getStationDataStatus(query));
    }
}