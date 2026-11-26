package com.bixww.sl.controller;
import com.bixww.sl.dto.LatestRsvrDto;
import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.sl.service.StRsvrRService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description 水库水情表Controller
 * @author water-platform
 * @date 2021-03-20 10:10:57
 */
@RestController
@Api(tags = "stRsvrR", description = "水库水情表")
@RequestMapping(value = "/sl/stRsvrR")
public class StRsvrRController {
    @Autowired
    private StRsvrRService reservoirService;

    @ApiOperation("获取历史水库水情")
    @GetMapping("/listHistoricalData")
    public CommonResult<List<StRsvrRDto>> listHistoricalData(RsvrQueryParam param) {
        return CommonResult.success(reservoirService.listHistoricalData(param));
    }

    /** 兼容 hydrolink 旧路径 /stRsvrR/list */
    @GetMapping("/list")
    @ApiOperation("兼容旧路径：历史水库水情")
    public CommonResult<List<StRsvrRDto>> listCompat(RsvrQueryParam param) {
        return CommonResult.success(reservoirService.listHistoricalData(param));
    }

    @ApiOperation("获取所有水库最新水情")
    @GetMapping("/listLatestWaterByStation")
    public CommonResult<List<LatestRsvrDto>> listLatestWaterByStation(RsvrQueryParam rsvrQueryParam) {
        return CommonResult.success(reservoirService.getLatestByStation(rsvrQueryParam));
    }

    /** 兼容 hydrolink 旧路径 /stRsvrR/listNew */
    @GetMapping("/listNew")
    @ApiOperation("兼容旧路径：各站最新水库水情")
    public CommonResult<List<LatestRsvrDto>> listNewCompat(RsvrQueryParam rsvrQueryParam) {
        return CommonResult.success(reservoirService.getLatestByStation(rsvrQueryParam));
    }
}
