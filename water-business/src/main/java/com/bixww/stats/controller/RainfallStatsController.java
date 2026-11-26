package com.bixww.stats.controller;

import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.StationTypeRainfallQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.stats.dto.AreaRainfallDto;
import com.bixww.stats.dto.HourDrpDto;
import com.bixww.stats.dto.StationDailyRainDto;
import com.bixww.stats.dto.StationHourDrpDto;
import com.bixww.stats.dto.StationRainDto;
import com.bixww.stats.query.AreaRainfallQuery;
import com.bixww.stats.service.RainfallStatsService;
import com.bixww.stats.vo.RainTotalVO;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author water-platform
 * @description 雨量统计Controller
 */
@Controller
@Api(tags = "rainfallStats", description = "雨量统计")
@RequestMapping(value = "/stats/rainfall")
public class RainfallStatsController {
    @Autowired
    private RainfallStatsService service;

    /**
     * 获取指定站点、指定时间段内的累计降雨量
     * 请求示例：GET /api/pptn/total?stcd=ST001&start=2024-01-01 00:00:00&end=2024-01-02 00:00:00
     */
    @GetMapping("/getTotalRain")
    @ResponseBody
    public CommonResult<List<RainTotalVO>> getTotalRain(
            @RequestParam("stcdList") List<String> stcdList,
            @RequestParam("start") LocalDateTime start,
            @RequestParam("end") LocalDateTime end) {

        // 1. 基础逻辑校验
        if (start.isAfter(end)) {
            return CommonResult.failed("开始时间不能晚于结束时间");
        }
        try {
            // 2. 调用 service 获取累计值
            List<RainTotalVO> list = service.getBatchAccumulatedRainVO(stcdList, start, end);

            // 3. 处理空值（如果该时间段没雨，返回 0 而不是 null）
            return CommonResult.success(list);

        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("查询异常：" + e.getMessage());
        }
    }

    /** 得到各站最新累计雨量 */
    @GetMapping("/listCumulativeRainByStation")
    @ApiOperation("查询各站累计降雨量")
    @ResponseBody
    public CommonResult<List<StationRainDto>> listCumulativeRainByStation(StationTypeRainfallQuery query) {
        List<StationRainDto> list = service.listCumulativeRainByStation(query);
        return CommonResult.success(list);
    }

    /**
     * 查询各站或单站指定时间段的日雨量
     * 如果不传 start/end，则默认昨天08:00 ~ 今天08:00
     */
    @GetMapping("/getDailyRain")
    @ApiOperation("查询各站或单站指定时间段的日雨量，可传 stcd")
    @ResponseBody
    public CommonResult<List<StationDailyRainDto>> getDailyRain(
            @RequestParam(required = false) String stcd,
            @RequestParam(required = false) LocalDateTime startTime, // yyyy-MM-dd HH:mm:ss
            @RequestParam(required = false) LocalDateTime endTime    // yyyy-MM-dd HH:mm:ss
    ) {
        return CommonResult.success(service.getDailyRainByTimeRange(stcd, startTime, endTime));
    }


    /** 查询某站逐小时累积降雨 */
    @GetMapping("/getHourlyCumulative")
    @ApiOperation("查询某站逐小时累积降雨")
    @ResponseBody
    public CommonResult<List<HourDrpDto>> getHourlyCumulative(RainfallDataQuery query) {
        return CommonResult.success(service.getHourlyCumulative(query));
    }

    /** 查询各站 1/3/6/12/24 小时累计降雨 */
    @GetMapping("/getHourlySumByIntervals")
    @ApiOperation("查询各站 1/3/6/12/24 小时累计降雨")
    @ResponseBody
    public CommonResult<List<StationHourDrpDto>> getHourlySumByIntervals(StationTimeSeriesQuery query) {
        return CommonResult.success(service.getHourlySumByIntervals(query));
    }

    /** 查询 TOP 降雨站点 */
    @GetMapping("/getTopRainStations")
    @ApiOperation("查询 TOP 降雨站点")
    @ResponseBody
    public CommonResult<List<StationRainDto>> getTopRainStations(TopRainStationQuery query) {
        return CommonResult.success(service.getTopRainStations(query));
    }

    /** 查询各站分时段降雨量 */
    @GetMapping("/getRainByIntervals")
    @ApiOperation("查询各站分时段降雨量")
    @ResponseBody
    public CommonResult<List<List<StationRainDto>>> getRainByIntervals(TopRainStationQuery query) {
        return CommonResult.success(service.getRainByIntervals(query));
    }

    /** 面雨量：dim=addvcd|rvnm|basin，一次只查一种维度 */
    @GetMapping("/listAreaRainfall")
    @ApiOperation("按行政区/河流/流域统计面雨量")
    @ResponseBody
    public CommonResult<List<AreaRainfallDto>> listAreaRainfall(AreaRainfallQuery query) {
        return CommonResult.success(service.listAreaRainfall(query));
    }
}
