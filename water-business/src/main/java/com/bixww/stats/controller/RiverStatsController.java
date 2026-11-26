package com.bixww.stats.controller;

import com.bixww.sl.dto.RiverStationAlertDto;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.stats.service.RiverStatsService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @description 河道水情统计表Controller
 * @author water-platform
 * @date 2021-03-20 10:10:08
 */
@RestController
@Api(tags = "stats", description = "河道水情统计表")
@RequestMapping(value = "/stats/river")
public class RiverStatsController {
    private final RiverStatsService service;

    public RiverStatsController(RiverStatsService service) {
        this.service = service;
    }

    @GetMapping("/listExceedWarning")
    public CommonResult<List<RiverStationAlertDto>> listExceedWarning(RiverQueryParam param) {
        return CommonResult.success(service.listExceedWarning(param));
    }

    @GetMapping("/listExceedGuarantee")
    public CommonResult<List<RiverStationAlertDto>> listExceedGuarantee(RiverQueryParam param) {
        return CommonResult.success(service.listExceedGuarantee(param));
    }

    @GetMapping("/minZ")
    public CommonResult<BigDecimal> getMinZ(RiverQueryParam param) {
        return CommonResult.success(service.getMinZ(param));
    }

    @GetMapping("/maxZ")
    public CommonResult<BigDecimal> getMaxZ(RiverQueryParam param) {
        return CommonResult.success(service.getMaxZ(param));
    }
}
