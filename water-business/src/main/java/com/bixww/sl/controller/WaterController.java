package com.bixww.sl.controller;

import com.bixww.sl.dto.MixedWaterLevelDto;
import com.bixww.sl.query.WaterQuery;
import com.bixww.sl.service.WaterService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sl/water")
@Api(tags = "水情（包括河道水库）")
public class WaterController {

    private final WaterService waterService;

    public WaterController(WaterService waterService) {
        this.waterService = waterService;
    }

    /** 得到历史雨量 */
    @GetMapping("/listLatest")
    @ApiOperation("查询各站最新水情")
    public CommonResult<List<MixedWaterLevelDto>> listLatest(WaterQuery query) {
        List<MixedWaterLevelDto> list = waterService.listLatest(query);
        return CommonResult.success(list);
    }
}
