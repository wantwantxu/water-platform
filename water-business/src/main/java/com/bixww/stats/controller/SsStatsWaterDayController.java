package com.bixww.stats.controller;

import com.bixww.stats.schedule.DailyStatsScheduleService;
import com.bixww.stats.service.SsStatsWaterDayService;
import com.bixww.stats.vo.DayavRiverVO;
import com.bixww.stats.vo.FlowTableResponseVO;
import com.bixww.stats.vo.WaterLevelTableResponseVO;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.Map;
import java.util.List;

@Controller
@Api(tags = "河道水情日表数据", description = "日表统计")
@RequestMapping("/stats/water/day")
public class SsStatsWaterDayController {

    @Resource
    private SsStatsWaterDayService ssStatsWaterDayService;
    @Resource
    private DailyStatsScheduleService dailyStatsScheduleService;

    /**
     * @param stcd 测站编码
     * @param year 年份
     */
    @ApiOperation("获取水位日表数据（用于图片中表格展示）")
    @GetMapping("/getFullWaterLevelTable")
    @ResponseBody
    public CommonResult<WaterLevelTableResponseVO> getFullWaterLevelTable(
            @RequestParam String stcd,
            @RequestParam(defaultValue = "2025") int year) {

        WaterLevelTableResponseVO data = ssStatsWaterDayService.getFullWaterLevelTable(stcd, year);
        return CommonResult.success(data);
    }

    /**
     * @param stcd 测站编码
     * @param year 年份
     */
    @ApiOperation("获取流量日表数据（用于图片中表格展示）")
    @GetMapping("/getFullFlowTable")
    @ResponseBody
    public CommonResult<FlowTableResponseVO> getFullFlowTable(
            @RequestParam String stcd,
            @RequestParam(defaultValue = "2025") int year) {

        FlowTableResponseVO data = ssStatsWaterDayService.getFullFlowTable(stcd, year);
        return CommonResult.success(data);
    }

    /**
     * 获取水位日表数据（用于图片中表格展示）
     * @param stcd 测站编码
     * @param year 年份
     * @return {1: [...], 2: [...], ..., 12: [...]}
     */
    @ApiOperation("获取水位日表数据（用于图片中表格展示）")
    @GetMapping("/getWaterLevelTable")
    @ResponseBody
    public CommonResult<Map<Integer, List<DayavRiverVO>>> getWaterLevelTable(
            @RequestParam String stcd,
            @RequestParam(defaultValue = "2025") int year) {

        Map<Integer, List<DayavRiverVO>> data = ssStatsWaterDayService.getMonthlyWaterLevelTable(stcd, year);
        return CommonResult.success(data);
    }

    @ApiOperation("手动补全最近一年日统计数据")
    @PostMapping("/backfillOneYear")
    @ResponseBody
    public CommonResult<Integer> backfillOneYear() {
        int count = dailyStatsScheduleService.backfillOneYear();
        return CommonResult.success(count);
    }
}