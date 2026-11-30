package com.bixww.sl.controller;

import com.bixww.sl.dto.CumulativeRainStationDto;
import com.bixww.sl.dto.DailyRainRangeResultDto;
import com.bixww.sl.dto.StPptnRDto;
import com.bixww.sl.query.CumulativeRainQuery;
import com.bixww.sl.query.DailyRainRangeQuery;
import com.bixww.sl.query.RainfallDataQuery;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.TopRainStationQuery;
import com.bixww.sl.service.StPptnRService;
import com.bixww.sl.util.StationAccessGuard;
import com.bixww.stats.dto.StationRainDto;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/sl/stPptnR")
@Api(tags = "降雨记录管理")
public class StPptnRController {

    private final StPptnRService rainService;

    public StPptnRController(StPptnRService rainService) {
        this.rainService = rainService;
    }

    /** 得到历史雨量 */
    @GetMapping("/listHistoricalData")
    @ApiOperation("查询各站累计降雨量")
    public CommonResult<List<StPptnRDto>> listHistoricalData(RainfallDataQuery query) {
        List<StPptnRDto> list = rainService.listHistoricalData(query);
        return CommonResult.success(list);
    }

    /** 兼容 hydrolink 旧路径 /stPptnR/list */
    @GetMapping("/list")
    @ApiOperation("兼容旧路径：分页/条件查询降雨记录")
    public CommonResult<List<StPptnRDto>> listCompat(StationTimeSeriesQuery query) {
        return CommonResult.success(rainService.listRainRecords(query));
    }

    /** 查询各站最新瞬时雨量 */
    @GetMapping("/listLatestInstantRain")
    @ApiOperation("查询各站最新瞬时雨量")
    public CommonResult<List<StationRainDto>> listLatestInstantRain(StationTimeSeriesQuery query) {
        return CommonResult.success(rainService.listLatestInstantRain(query));
    }

    /** 兼容 hydrolink 旧路径 /stPptnR/listRainStation */
    @GetMapping("/listRainStation")
    @ApiOperation("兼容旧路径：各站最新瞬时雨量")
    public CommonResult<List<StationRainDto>> listRainStationCompat(StationTimeSeriesQuery query) {
        return CommonResult.success(rainService.listLatestInstantRain(query));
    }


    /** 批量新增降雨记录 */
    @PostMapping("/insertBatch")
    @ApiOperation("批量新增降雨记录")
    @PreAuthorize("hasAnyRole('role_admin', 'role_operator')")
    public CommonResult<Integer> insertBatch(@RequestBody List<StPptnRDto> list) {
        StationAccessGuard.checkStations(list.stream().map(StPptnRDto::getStcd).collect(Collectors.toList()));
        int count = rainService.saveBatchRain(list);
        return CommonResult.success(count);
    }

    /** 查询各站最新降雨记录 */
    @GetMapping("/getLatestRain")
    @ApiOperation("查询各站最新降雨记录")
    public CommonResult<List<StPptnRDto>> getLatestRain(StationTimeSeriesQuery query) {
        return CommonResult.success(rainService.getLatestRain(query));
    }

    @GetMapping("/getCumulativeRainByHours")
    @ApiOperation("查询各站指定小时窗口累计雨量")
    public CommonResult<List<CumulativeRainStationDto>> getCumulativeRainByHours(CumulativeRainQuery query) {
        return CommonResult.success(rainService.getCumulativeRainByHours(query));
    }

    /** 雨量排行 TOP N（hydrolink 首页雨情面板） */
    @GetMapping("/listTopRainStation")
    @ApiOperation("时段内雨量最大站点排行")
    public CommonResult<List<StPptnRDto>> listTopRainStation(TopRainStationQuery query) {
        return CommonResult.success(rainService.listTopRainStations(query));
    }

    /** 超阈值站点列表（hydrolink 首页超警戒面板） */
    @GetMapping("/listTopBeyondStation")
    @ApiOperation("时段内超阈值站点列表")
    public CommonResult<List<StPptnRDto>> listTopBeyondStation(TopRainStationQuery query) {
        return CommonResult.success(rainService.listTopRainStations(query));
    }

    /** 查询超警戒站点数量 */
    @GetMapping("/countExceedingThreshold")
    @ApiOperation("查询超警戒站点数量")
    public CommonResult<Integer> countExceedingThreshold(TopRainStationQuery query) {
        return CommonResult.success(rainService.countExceedingThreshold(query));
    }

    /** 分页查询降雨记录 */
    @GetMapping("/listRainRecords")
    @ApiOperation("分页查询降雨记录")
    public CommonResult<List<StPptnRDto>> listRainRecords(StationTimeSeriesQuery query) {
        return CommonResult.success(rainService.listRainRecords(query));
    }

    /** 新增单条降雨记录 */
    @PostMapping
    @ApiOperation("新增单条降雨记录")
    @PreAuthorize("hasAnyRole('role_admin', 'role_operator')")
    public CommonResult<Integer> insertRain(@RequestBody StPptnRDto dto) {
        StationAccessGuard.checkStations(Collections.singletonList(dto.getStcd()));
        return CommonResult.success(rainService.insertRain(dto));
    }

    /** 删除降雨记录 */
    @DeleteMapping
    @ApiOperation("删除降雨记录")
    @PreAuthorize("hasAnyRole('role_admin', 'role_operator')")
    public CommonResult<Integer> deleteRain(StationTimeSeriesQuery query) {
        StationAccessGuard.checkStations(query.getStcdList() != null && !query.getStcdList().isEmpty()
                ? query.getStcdList() : Collections.singletonList(query.getStcd()));
        return CommonResult.success(rainService.deleteRain(query));
    }

    /** 更新降雨记录 */
    @PutMapping
    @ApiOperation("更新降雨记录")
    @PreAuthorize("hasAnyRole('role_admin', 'role_operator')")
    public CommonResult<Integer> updateRain(@RequestBody StPptnRDto dto) {
        StationAccessGuard.checkStations(Collections.singletonList(dto.getStcd()));
        return CommonResult.success(rainService.updateRain(dto));
    }

    /** 查询记录数量 */
    @GetMapping("/countRainRecords")
    @ApiOperation("查询记录数量")
    public CommonResult<Integer> countRainRecords(StationTimeSeriesQuery query) {
        return CommonResult.success(rainService.countRainRecords(query));
    }

    /** 按日期范围查询各站日雨量（支持测站名模糊查询） */
    @GetMapping("/listDailyRainByDateRange")
    @ApiOperation("按日期范围查询每天日雨量（返回测站编码、测站名称及日期列）")
    public CommonResult<DailyRainRangeResultDto> listDailyRainByDateRange(DailyRainRangeQuery query) {
        if (query == null || query.getStartDate() == null || query.getEndDate() == null) {
            return CommonResult.failed("开始日期和结束日期不能为空");
        }
        if (query.getStartDate().isAfter(query.getEndDate())) {
            return CommonResult.failed("开始日期不能晚于结束日期");
        }
        return CommonResult.success(rainService.listDailyRainByDateRange(query));
    }
}
