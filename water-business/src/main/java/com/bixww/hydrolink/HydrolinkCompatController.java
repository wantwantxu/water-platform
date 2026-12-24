package com.bixww.hydrolink;

import com.bixww.common.vo.CommonResult;
import com.bixww.hydrolink.service.HydrolinkMapLayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
public class HydrolinkCompatController {

    private final HydrolinkMapLayerService service;

    public HydrolinkCompatController(HydrolinkMapLayerService service) {
        this.service = service;
    }

    @GetMapping("/ss/dangerArea/info/list")
    public CommonResult<List<Map<String, Object>>> dangerAreaList() {
        return CommonResult.success(service.listDangerAreas());
    }

    @GetMapping("/ss/dangerArea/warn/list")
    public CommonResult<List<Map<String, Object>>> dangerAreaWarn() {
        return CommonResult.success(Collections.emptyList());
    }

    @GetMapping("/ss/hexinzhouislandInfo/list")
    public CommonResult<List<Map<String, Object>>> islands() {
        return CommonResult.success(service.listIslands());
    }

    @GetMapping("/ss/basin/listBasin")
    public CommonResult<List<Map<String, Object>>> listBasin() {
        return CommonResult.success(service.listBasins());
    }

    @GetMapping("/tdt/tdt/geocoder")
    public CommonResult<Map<String, Object>> geocoder(@RequestParam(value = "postStr", required = false) String postStr) {
        return CommonResult.success(service.geocode(postStr));
    }

    @GetMapping("/ss/warn/listWarnInfo")
    public CommonResult<List<Map<String, Object>>> warnInfo() {
        return CommonResult.success(service.listWarnInfo());
    }

    @GetMapping({"/ss/sh/list", "/sl/stPptnR/getShList"})
    public CommonResult<List<Map<String, Object>>> shList() {
        return CommonResult.success(service.listRainStations());
    }

    @GetMapping({"/ss/swz/list", "/sl/water/getSwzList"})
    public CommonResult<List<Map<String, Object>>> swzList() {
        return CommonResult.success(service.listWaterStations());
    }
}
