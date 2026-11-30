package com.bixww.sl.controller;

import com.bixww.sl.dto.StRiverRDto;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.sl.service.StRiverRService;
import com.bixww.sl.util.StationAccessGuard;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description 河道水情表Controller
 * @author water-platform
 * @date 2021-03-20 10:10:08
 */
@RestController
@Api(tags = "stRiverR", description = "河道水情表")
@RequestMapping(value = "/sl/stRiverR")
public class StRiverRController {
    private final StRiverRService service;

    public StRiverRController(StRiverRService service) {
        this.service = service;
    }

    @GetMapping("/listHistoricalData")
    public CommonResult<List<StRiverRDto>> listHistoricalData(RiverQueryParam param) {
        return CommonResult.success(service.listHistoricalData(param));
    }

    @GetMapping("/listLatestWaterByStation")
    public CommonResult<List<StRiverRDto>> listLatestWaterByStation(RiverQueryParam param) {
        return CommonResult.success(service.listLatestWaterByStation(param));
    }


    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('role_admin', 'role_operator')")
    public CommonResult<Integer> saveOrUpdateBatch(@RequestBody List<StRiverRDto> list) {
        StationAccessGuard.checkStations(list.stream().map(StRiverRDto::getStcd).collect(Collectors.toList()));
        return CommonResult.success(service.saveOrUpdateBatch(list));
    }
}
