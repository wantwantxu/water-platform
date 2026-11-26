package com.bixww.stats.controller;

import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.stats.service.RsvrStatsService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @description 水库水情统计Controller
 * @author water-platform
 * @date 2021-03-20 10:10:57
 */
@RestController
@Api(tags = "stRsvrR", description = "水库水情统计")
@RequestMapping(value = "/stats/rsvr")
public class RsvrStatsController {
    @Autowired
    private RsvrStatsService rsvrStatsService;

    @ApiOperation("超汛限水位水库")
    @GetMapping("/listExceedFloodLimit")
    public CommonResult<List<StRsvrRDto>> listExceedFloodLimit(RsvrQueryParam param) {
        return CommonResult.success(rsvrStatsService.listExceedFloodLimit(param));
    }

    @ApiOperation("超保证水位水库")
    @GetMapping("/listExceedCheckLevel")
    public CommonResult<List<StRsvrRDto>> listExceedCheckLevel(RsvrQueryParam param) {
        return CommonResult.success(rsvrStatsService.listExceedCheckLevel(param));
    }

    @ApiOperation("同时超保证或汛限水位（重点关注）")
    @GetMapping("/listExceedAnyLimit")
    public CommonResult<List<StRsvrRDto>> exceedAny(RsvrQueryParam param) {
        return CommonResult.success(rsvrStatsService.listExceedAnyLimit(param));
    }


    @ApiOperation("当前总蓄水量（亿m³）")
    @GetMapping("/getLatestTotalStorage")
    public CommonResult<Double> totalStorage() {
        return CommonResult.success(rsvrStatsService.getLatestTotalStorage());
    }
}
